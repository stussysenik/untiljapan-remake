(ns untiljapan.slides.visualizer
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]
            [re-frame.core :as rf]
            [untiljapan.components.atoms :as atoms]
            [untiljapan.palette :as palette]
            [untiljapan.audio :as audio]))

(def slide-layers
  {:layout      "relative w-full h-screen flex flex-col items-center justify-center overflow-hidden"
   :aesthetic   "bg-base text-content"
   :interactive ""})

(defonce ^:private view-state (atom {:raf nil :cleanup nil :pan-pos 0.0}))

;; Helper to repeat string
(defn- str-repeat [s n]
  (apply str (repeat n s)))

;; --- Circular ASCII text ring drawing helper ---
(defn- draw-ascii-ring! [ctx cx cy radius text-str angle-offset color scale-factor amp char-w]
  (set! (.-fillStyle ctx) color)
  (let [r (+ radius (* amp scale-factor))
        num-chars (max 6 (int (/ (* 2 Math/PI r) (* char-w 1.05))))
        len (count text-str)]
    (dotimes [j num-chars]
      (let [char-idx (mod j len)
            char-to-draw (str (.charAt text-str char-idx))
            angle (+ angle-offset (* j (/ (* 2 Math/PI) num-chars)))
            px (+ cx (* (js/Math.cos angle) r))
            py (+ cy (* (js/Math.sin angle) r))]
        (.fillText ctx char-to-draw px py)))))

;; --- Render function for ASCII Visualizer Canvas ---
(defn- draw-ascii-terminal! [canvas raf-state theme color-mode]
  (let [ctx (.getContext canvas "2d")
        char-h 14
        ;; Set font to measure Monaco/monospace character width
        _ (set! (.-font ctx) "11px ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace")
        char-w (.-width (.measureText ctx "M"))]
    (letfn [(frame []
              (let [w (.-clientWidth canvas)
                    h (.-clientHeight canvas)
                    dpr (or (.-devicePixelRatio js/window) 1)
                    cols (max 20 (int (js/Math.floor (/ w char-w))))
                    rows (max 10 (int (js/Math.floor (/ h char-h))))]
                ;; Handle resizing
                (when (or (not= (.-width canvas) (* w dpr))
                          (not= (.-height canvas) (* h dpr)))
                  (set! (.-width canvas) (* w dpr))
                  (set! (.-height canvas) (* h dpr))
                  (.scale ctx dpr dpr))

                ;; CRT trails / black/cream fade
                (set! (.-font ctx) "11px ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace")
                (set! (.-fillStyle ctx) (if (= theme :dark) "rgba(10, 10, 10, 0.22)" "rgba(250, 250, 250, 0.22)"))
                (.fillRect ctx 0 0 w h)

                ;; Spectrum data fetch
                (let [playing? (audio/running?)
                      spec (if playing?
                             (audio/spectrum!)
                             (let [t (/ (.now js/performance) 1000.0)
                                   mock-bands (js/Float32Array. 48)]
                               (dotimes [i 48]
                                 (aset mock-bands i (+ 0.02 (* 0.03 (js/Math.sin (+ t (* i 0.15)))))))
                               {:bands mock-bands
                                :bass  (+ 0.04 (* 0.02 (js/Math.sin t)))
                                :mid   (+ 0.03 (* 0.02 (js/Math.sin (* t 1.25))))
                                :high  (+ 0.01 (* 0.01 (js/Math.sin (* t 1.5))))
                                :level (+ 0.03 (* 0.02 (js/Math.sin t)))}))
                      ;; Colors depending on theme
                      normal-color (if (= theme :dark) "rgba(250, 250, 250, 0.8)" "rgba(10, 10, 10, 0.8)")
                      brand-color  (str "rgba(" (palette/accent-rgb) ", 0.95)")
                      purple-accent (str "rgba(" (palette/accent-rgb) ", 0.9)")
                      dim-color    (if (= theme :dark) "rgba(250, 250, 250, 0.28)" "rgba(10, 10, 10, 0.28)")]

                  ;; 1. Header — the signal reads as data; the grade
                  ;; and theme are shown by the ink, never named.

                  ;; 1. Header (Line 1 & 2) — the signal reads as data;
                  ;; the grade and theme are shown by the ink, never
                  ;; named.
                  (set! (.-fillStyle ctx) normal-color)
                  (.fillText ctx (str-repeat "=" cols) 4 14)
                  (let [bass-bars (int (* (:bass spec) 10))
                        bass-str (str "[" (str-repeat "=" (max 0 (min 10 bass-bars))) (str-repeat " " (max 0 (min 10 (- 10 bass-bars)))) "]")
                        level-cells (atoms/cells (max 0 (min 3 (int (* (:level spec) 3.5)))) 3)
                        bass-cells (atoms/cells (max 0 (min 3 (int (* (:bass spec) 3.5)))) 3)
                        header-text (str "UNTILJAPAN · TERMINAL — "
                                         bass-str " " bass-cells
                                         " · " level-cells
                                         " · " (atoms/ticks (mod (int (/ (.now js/performance) 1000.0)) 9) 8))]
                    (.fillText ctx header-text 4 28))
                  (.fillText ctx (str-repeat "=" cols) 4 42)

                  ;; 2. Footer (Bottom lines)
                  (let [footer-y (* (- rows 2) char-h)]
                    (.fillText ctx (str-repeat "=" cols) 4 footer-y)
                    (let [level-cells (atoms/cells (max 0 (min 3 (int (* (:level spec) 3.5)))) 3)
                          footer-text (str "TRANSMISSION ◉ — " level-cells)]
                      (.fillText ctx footer-text 4 (+ footer-y char-h))))

                  ;; 3. Main columns
                  (let [col-split (int (* cols 0.45))
                        col-start (inc col-split)
                        main-start-row 4
                        main-end-row (- rows 3)]

                    ;; --- LEFT SIDE: Audio-Reactive ASCII Vinyl Record (discrete Blonde / pgLang theme) ---
                    (let [total-bars (- main-end-row main-start-row)
                          time-sec (/ (.now js/performance) 1000.0)
                          spin-angle (* time-sec 0.6)
                          cx (int (* col-split char-w 0.5))
                          cy (int (* (+ main-start-row (/ total-bars 2)) char-h))
                          bass-amp (:bass spec)
                          mid-amp (:mid spec)
                          high-amp (:high spec)
                          level-amp (:level spec)
                          scale-r (js/Math.min 1.0 (/ (* col-split char-w) 480.0))]
                      
                      ;; Spindle center hole
                      (set! (.-fillStyle ctx) brand-color)
                      (.fillText ctx "O" cx cy)
                      
                      ;; Concentric text rings representing the vinyl (featuring circular lyric streams)
                      (draw-ascii-ring! ctx cx cy (* 24 scale-r) "UNTILJAPAN • " (* -1.0 spin-angle) normal-color (* 4.0 scale-r) level-amp char-w)
                      (draw-ascii-ring! ctx cx cy (* 40 scale-r) "- • - • " spin-angle dim-color (* 6.0 scale-r) high-amp char-w)
                      (draw-ascii-ring! ctx cx cy (* 60 scale-r) "UNTILJAPAN · UJ · MMXXIV · " (* 0.7 spin-angle) normal-color (* 8.0 scale-r) mid-amp char-w)
                      (draw-ascii-ring! ctx cx cy (* 80 scale-r) "• . • . " (* -0.5 spin-angle) dim-color (* 10.0 scale-r) mid-amp char-w)
                      (draw-ascii-ring! ctx cx cy (* 100 scale-r) "UNTILJAPAN • UJ-RECORD-DECK • " (* 0.4 spin-angle) brand-color (* 12.0 scale-r) bass-amp char-w)
                      (draw-ascii-ring! ctx cx cy (* 118 scale-r) "██░░██░░" (* -0.3 spin-angle) dim-color (* 15.0 scale-r) bass-amp char-w)
                      
                      ;; Mechanical tone arm/stylus riding on the record
                      (let [arm-tremble (* 2.0 bass-amp (js/Math.sin (* time-sec 60.0)))
                            arm-color dim-color
                            stylus-color brand-color]
                        (set! (.-fillStyle ctx) arm-color)
                        ;; Base pivot
                        (.fillText ctx "O====" (+ cx (* 90 scale-r)) (- cy (* 110 scale-r)))
                        ;; Tone arm pipe pieces
                        (.fillText ctx "\\\\" (+ cx (* 90 scale-r) arm-tremble) (- cy (* 96 scale-r)))
                        (.fillText ctx " \\\\" (+ cx (* 86 scale-r) arm-tremble) (- cy (* 82 scale-r)))
                        (.fillText ctx "  \\\\" (+ cx (* 82 scale-r) arm-tremble) (- cy (* 68 scale-r)))
                        (.fillText ctx "   \\\\" (+ cx (* 78 scale-r) arm-tremble) (- cy (* 54 scale-r)))
                        (set! (.-fillStyle ctx) stylus-color)
                        (.fillText ctx "    \\===*[Stylus]" (+ cx (* 74 scale-r) arm-tremble) (- cy (* 40 scale-r)))))

                    ;; Divider Line
                    (set! (.-fillStyle ctx) dim-color)
                    (dotimes [i (- main-end-row main-start-row)]
                      (let [row-y (+ main-start-row i)]
                        (.fillText ctx "|" (* col-split char-w) (* row-y char-h))))

                    ;; --- RIGHT SIDE: live spectrum — the signal itself.
                    ;; 32 bands, one column each; the bar height is the
                    ;; band level, re-read every frame. No labels: the
                    ;; sound IS the display.
                    (let [total-code-rows (- main-end-row main-start-row)
                          bands (:bands spec)
                          bar-cols (min 32 (max 16 (int (/ (- cols col-split) 2))))
                          gap-cols (if (>= (- cols col-split) 40) 2 1)
                          start-x (+ col-split 2)]
                      (dotimes [i bar-cols]
                        (let [band (aget bands (mod (* i 3) 48))
                              bar-h (max 1 (int (* total-code-rows band)))
                              top (- (+ main-start-row total-code-rows) bar-h)
                              color (if (< i 8) purple-accent
                                       (if (< i 24) brand-color normal-color))
                              x (* (+ start-x (* i (+ 1 gap-cols))) char-w)]
                          (set! (.-fillStyle ctx) color)
                          (dotimes [r bar-h]
                            (.fillText ctx "█" x (* (+ top r) char-h))))))))

                (reset! raf-state (js/requestAnimationFrame frame))))]
      (frame))))

;; --- Setup Initial Size Helper ---
(defn- setup-size! [canvas]
  (let [dpr (or (.-devicePixelRatio js/window) 1)]
    (set! (.-width canvas) (* (.-clientWidth canvas) dpr))
    (set! (.-height canvas) (* (.-clientHeight canvas) dpr))))

;; --- Visualizer Canvas Component ---
(defn visualizer-canvas []
  (let [theme (rf/subscribe [:theme])
        color-mode (rf/subscribe [:color-mode])]
    (r/create-class
     {:component-did-mount
      (fn [this]
        (let [canvas (rdom/dom-node this)
              raf (atom nil)]
          (setup-size! canvas)
          (draw-ascii-terminal! canvas raf @theme @color-mode)
          (swap! view-state assoc :raf raf :cleanup (fn []
                                                      (when @raf
                                                        (js/cancelAnimationFrame @raf)
                                                        (reset! raf nil))))))
      :component-did-update
      (fn [this _]
        ;; Re-trigger loop if theme/grade changes to update styles instantly
        (let [canvas (rdom/dom-node this)
              _ (when-let [c (:cleanup @view-state)] (c))
              raf (atom nil)]
          (draw-ascii-terminal! canvas raf @theme @color-mode)
          (swap! view-state assoc :raf raf :cleanup (fn []
                                                      (when @raf
                                                        (js/cancelAnimationFrame @raf)
                                                        (reset! raf nil))))))
      :component-will-unmount
      (fn []
        (when-let [cleanup (:cleanup @view-state)]
          (cleanup)
          (swap! view-state assoc :raf nil :cleanup nil)))
      :reagent-render
      (fn []
        [:canvas {:class (atoms/cx "absolute inset-0 w-full h-full block")}])})))

;; --- Play/Pause Audio Controls ---
(def play-button-layers
  {:layout      "w-16 h-16 rounded-full border flex items-center justify-center"
   :aesthetic   "border-content/30 text-content"
   :interactive "transition-all duration-500"
   :dynamic     ""})

(defn audio-controls []
  (let [audio (rf/subscribe [:audio-state])]
    (fn []
      (let [{:keys [playing? volume]} @audio]
        [:div {:class (atoms/cx "flex items-center gap-8 bg-base/80 backdrop-blur-md px-6 py-3 rounded-full border border-content/10")}
         [:button {:data-cursor "link"
                   :class (atoms/cx (:layout play-button-layers)
                                   (:aesthetic play-button-layers)
                                   (:interactive play-button-layers)
                                   (if playing?
                                     "border-brand text-brand"
                                     "hover:border-brand hover:text-brand"))
                   :on-click #(rf/dispatch [:audio/toggle])}
          (if playing? [atoms/icon-pause] [atoms/icon-play])]
         [:div {:class (atoms/cx "flex items-center gap-3")}
          [:span {:class (atoms/cx "text-[9px] tracking-[0.3em] uppercase text-content/50")} "Vol"]
          [:input {:class "volume w-28"
                   :type "range" :min 0 :max 1 :step 0.01 :value volume
                   :on-change #(rf/dispatch [:audio/set-volume (js/parseFloat (.. % -target -value))])}]]
         [:div {:class (atoms/cx "flex items-center gap-2 text-[9px] tracking-[0.3em] uppercase")}
          (when playing?
            [:span {:class (atoms/cx "w-2 h-2 rounded-full bg-brand animate-pulse")}])
          [:span {:class (atoms/cx (if playing? "text-brand" "text-content/40"))}
           (if playing? "Live — Generative Ambient" "Tap to Listen")]]]))))

;; --- Visualizer Slide ---
(defn slide-visualizer []
  (let [playing? (rf/subscribe [:audio-playing?])]
    (fn []
      [:section {:data-slide "visualizer"
                 :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers) "crt-effect crt-flicker")}
       [visualizer-canvas]
       
       ;; Retro text label overlays
       [:div {:class (atoms/cx "absolute inset-0 z-10 pointer-events-none flex flex-col items-center justify-center opacity-0 transition-opacity duration-[2000ms] ease-out [.slide-in-view_&]:opacity-100 delay-500")}
        [:p {:class (atoms/cx "font-serif text-4xl md:text-6xl text-content/95 tracking-widest text-center px-6 transition-all duration-700"
                              (if @playing? "opacity-20 scale-95" "opacity-100 scale-100 animate-pulse-soft"))}
         "The Void"]
        [:p {:class (atoms/cx "mt-6 text-[10px] tracking-[0.5em] uppercase text-content/50 font-sans")}
         "The Deck"]]

       [:div {:class (atoms/cx "absolute top-24 right-8 md:right-12 z-20 text-[9px] tracking-[0.4em] uppercase text-content/40 [writing-mode:vertical-rl] select-none opacity-0 transition-all duration-1000 ease-out [.slide-in-view_&]:opacity-100 delay-[1200ms]")}
        "虚空 — The Void"]])))
