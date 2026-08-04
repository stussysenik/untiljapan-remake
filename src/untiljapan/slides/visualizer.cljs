(ns untiljapan.slides.visualizer
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]
            [re-frame.core :as rf]
            [untiljapan.components.atoms :as atoms]
            [untiljapan.audio :as audio]))

(def slide-layers
  {:layout      "relative w-full h-screen flex flex-col items-center justify-center overflow-hidden"
   :aesthetic   "bg-base text-content"
   :interactive ""})

(defonce ^:private view-state (atom {:raf nil :cleanup nil :scroll-pos 0.0}))

;; --- Intermediate Representation (IR) Code Source for Compiler Switch Aesthetic ---
(def ir-code-source
  ["(ns untiljapan.compiler.ir"
   "  (:require [cljs.compiler :as cljs]"
   "            [untiljapan.audio :as audio]))"
   ""
   ";; INTERMEDIATE REPRESENTATION (IR) GENERATOR"
   "define i32 @process_audio_frame(double* %spectrum, i32 %size) {"
   "  entry:"
   "    %bass = call double @get_band_range(%spectrum, i32 0, i32 4)"
   "    %mid  = call double @get_band_range(%spectrum, i32 4, i32 24)"
   "    %high = call double @get_band_range(%spectrum, i32 24, i32 48)"
   "    "
   "    ;; Trigger compilation/switch dynamic threshold"
   "    %threshold = fcmp ugt double %bass, 0.82"
   "    br i1 %threshold, label %beat_detect, label %idle_state"
   ""
   "  beat_detect:"
   "    %g_val = call i32 @trigger_glitch_vhs(double %bass)"
   "    %mix   = fadd double %mid, %high"
   "    %vol   = call double @audio_get_volume()"
   "    %gain  = fmul double %mix, %vol"
   "    call void @set_vhs_tracking(double %gain)"
   "    br label %exit"
   ""
   "  idle_state:"
   "    call void @set_vhs_tracking(double 0.05)"
   "    br label %exit"
   ""
   "  exit:"
   "    %ret_val = phi i32 [ %g_val, %beat_detect ], [ 0, %idle_state ]"
   "    ret i32 %ret_val"
   "}"
   ""
   "define void @render_ascii_matrix(i8* %grid, i32 %cols, i32 %rows) {"
   "  %idx = alloca i32, align 4"
   "  store i32 0, i32* %idx"
   "  br label %loop_cond"
   ""
   "  loop_cond:"
   "    %1 = load i32, i32* %idx"
   "    %2 = mul i32 %cols, %rows"
   "    %cmp = icmp slt i32 %1, %2"
   "    br i1 %cmp, label %loop_body, label %loop_exit"
   ""
   "  loop_body:"
   "    %i = load i32, i32* %idx"
   "    %offset = getelementptr inbounds i8, i8* %grid, i32 %i"
   "    %rand = call i32 @rand_char_code()"
   "    %char = trunc i32 %rand to i8"
   "    store i8 %char, i8* %offset"
   "    %next = add nsw i32 %i, 1"
   "    store i32 %next, i32* %idx"
   "    br label %loop_cond"
   ""
   "  loop_exit:"
   "    ret void"
   "}"
   ""
   ";; ASM GENERATION - INTEL SYNTAX"
   "global _process_audio_frame"
   "_process_audio_frame:"
   "  PUSH EBP"
   "  MOV EBP, ESP"
   "  SUB ESP, 16"
   "  MOV EAX, [EBP + 8]   ; spectrum array"
   "  MOV EDX, [EBP + 12]  ; array size"
   "  FLD QWORD [EAX]      ; load spectrum[0]"
   "  FCOMP QWORD [rel _BASS_THRESHOLD]"
   "  FNSTSW AX"
   "  SAHF"
   "  JP .decay_flow"
   "  JC .decay_flow"
   ".beat_flow:"
   "  CALL _trigger_glitch_vhs"
   "  JMP .done"
   ".decay_flow:"
   "  XOR EAX, EAX"
   ".done:"
   "  MOV ESP, EBP"
   "  POP EBP"
   "  RET"
   ""
   ";; CLJS CORE CAROUSEL ROUTING"
   "(defn navigate-to [db to-id]"
   "  (let [curr (:active-slide db)]"
   "    (-> db"
   "        (assoc-in [:transition :status] :switching)"
   "        (assoc-in [:transition :from] curr)"
   "        (assoc-in [:transition :to] to-id))))"
   ""
   "(rf/reg-event-fx :carousel/go-to"
   "  (fn [{:keys [db]} [_ id]]"
   "    {:db (navigate-to db id)"
   "     :dispatch-later [{:ms 750 :dispatch [:resolve id]}]}))"
   ""
   ";; STATUS: COMPILATION SUCCESSFUL"
   ";; MEMORY OPTIMIZATION PASS... DONE"
   ";; LOFI NOSTALGIA HUM GENERATED"
   ";; BALLET PARTICLES SPAWNED: 120"
   ";; VHS TRACKING LOCK STATUS: OK"
   ";; -----------------------------------------"])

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
(defn- draw-ascii-terminal! [canvas raf-state theme]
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
                      brand-color  (if (= theme :dark) "rgba(251, 135, 94, 0.95)" "rgba(230, 80, 40, 0.95)")
                      purple-accent (if (= theme :dark) "rgba(187, 153, 255, 0.9)" "rgba(120, 60, 200, 0.9)")
                      dim-color    (if (= theme :dark) "rgba(250, 250, 250, 0.28)" "rgba(10, 10, 10, 0.28)")]

                  ;; Update scrolling position of IR Code
                  (swap! view-state update :scroll-pos #(+ % 0.03 (* (:level spec) 0.5)))

                  ;; 1. Header (Line 1 & 2)
                  (set! (.-fillStyle ctx) normal-color)
                  (.fillText ctx (str-repeat "=" cols) 4 14)
                  (let [bass-pct (int (* (:bass spec) 100))
                        bass-bars (int (* (:bass spec) 10))
                        bass-str (str "[" (str-repeat "=" (max 0 (min 10 bass-bars))) (str-repeat " " (max 0 (min 10 (- 10 bass-bars)))) "]")
                        header-text (str "[UJ-COMPILER DECK]   STATUS: " (if playing? "LIVE FEED" "IDLE STBY")
                                         " | THEME: " (if (= theme :dark) "CRT-DARK" "E-PAPER")
                                         " | BASS: " bass-str " " bass-pct "%"
                                         " | LVL: " (int (* (:level spec) 100)) "%")]
                    (.fillText ctx header-text 4 28))
                  (.fillText ctx (str-repeat "=" cols) 4 42)

                  ;; 2. Footer (Bottom lines)
                  (let [footer-y (* (- rows 2) char-h)]
                    (.fillText ctx (str-repeat "=" cols) 4 footer-y)
                    (let [time-str (.toLocaleTimeString (js/Date.))
                          footer-text (str "[TRANSMISSION DECK sn-0982]  "
                                           " -- TIME: " time-str
                                           " -- FPS: 60"
                                           " -- AUDIO DECAY: AUTO"
                                           " -- CHAR GRID: " cols "x" rows)]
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
                      (draw-ascii-ring! ctx cx cy (* 60 scale-r) "UNTILJAPAN • UJ-2024 • " (* 0.7 spin-angle) normal-color (* 8.0 scale-r) mid-amp char-w)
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

                    ;; --- RIGHT SIDE: scrolling IR Code ---
                    (let [total-code-rows (- main-end-row main-start-row)
                          scroll-idx @view-state
                          start-offset (:scroll-pos scroll-idx)]
                      (dotimes [i total-code-rows]
                        (let [row-y (+ main-start-row i)
                              line-idx (mod (int (+ i start-offset)) (count ir-code-source))
                              line-str (nth ir-code-source line-idx)
                              ;; Simple highlight check
                              color (cond
                                      (or (.includes line-str ";;") (.includes line-str ";")) dim-color
                                      (or (.includes line-str "define") (.includes line-str "defn")) brand-color
                                      (or (.includes line-str "MOV") (.includes line-str "RET") (.includes line-str "PUSH")) purple-accent
                                      :else normal-color)]
                          (set! (.-fillStyle ctx) color)
                          (.fillText ctx line-str (* (+ col-split 2) char-w) (* row-y char-h)))))))

                (reset! raf-state (js/requestAnimationFrame frame))))]
      (frame))))

;; --- Setup Initial Size Helper ---
(defn- setup-size! [canvas]
  (let [dpr (or (.-devicePixelRatio js/window) 1)]
    (set! (.-width canvas) (* (.-clientWidth canvas) dpr))
    (set! (.-height canvas) (* (.-clientHeight canvas) dpr))))

;; --- Visualizer Canvas Component ---
(defn visualizer-canvas []
  (let [theme (rf/subscribe [:theme])]
    (r/create-class
     {:component-did-mount
      (fn [this]
        (let [canvas (rdom/dom-node this)
              raf (atom nil)]
          (setup-size! canvas)
          (draw-ascii-terminal! canvas raf @theme)
          (swap! view-state assoc :raf raf :cleanup (fn []
                                                      (when @raf
                                                        (js/cancelAnimationFrame @raf)
                                                        (reset! raf nil))))))
      :component-did-update
      (fn [this _]
        ;; Re-trigger loop if theme changes to update color styles instantly
        (let [canvas (rdom/dom-node this)
              _ (when-let [c (:cleanup @view-state)] (c))
              raf (atom nil)]
          (draw-ascii-terminal! canvas raf @theme)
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
        [:canvas {:class (atoms/cx "absolute inset-0 w-full h-[120%] -top-[10%] block will-change-transform")
                 :style {:transform "translateY(calc(var(--scroll-y, 0px) * 0.2))"}}])})))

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
         [:button {:class (atoms/cx (:layout play-button-layers)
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
  (let [playing? (rf/subscribe [:audio-playing?])
        theme (rf/subscribe [:theme])]
    (fn []
      [:section {:data-slide "visualizer"
                 :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers) "crt-effect crt-flicker")}
       [visualizer-canvas]
       
       ;; Retro text label overlays
       [:div {:class (atoms/cx "absolute top-24 left-10 z-20 pointer-events-none font-mono text-[9px] tracking-[0.3em] uppercase opacity-40")}
        "// PORT COMPILATION ENGINE"]
       
       [:div {:class (atoms/cx "absolute inset-0 z-10 pointer-events-none flex flex-col items-center justify-center opacity-0 transition-opacity duration-[2000ms] ease-out [.slide-in-view_&]:opacity-100 delay-500")
              :style {:transform "translateY(calc(var(--scroll-y, 0px) * -0.1))"}}
        [:p {:class (atoms/cx "font-serif text-4xl md:text-6xl text-content/95 tracking-widest text-center px-6 transition-all duration-700"
                              (if @playing? "opacity-20 scale-95" "opacity-100 scale-100 animate-pulse-soft"))}
         "The Void"]
        [:p {:class (atoms/cx "mt-6 text-[10px] tracking-[0.5em] uppercase text-content/50 font-sans")}
         "Compiler IR & ASCII Spectrum Deck"]]

       ;; Controls overlay
       [:div {:class (atoms/cx "absolute inset-x-0 bottom-12 z-20 flex justify-center opacity-0 translate-y-12 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-[1000ms]")}
        [audio-controls]]

       [:div {:class (atoms/cx "absolute top-24 right-8 md:right-12 z-20 text-[9px] tracking-[0.4em] uppercase text-content/40 [writing-mode:vertical-rl] select-none opacity-0 transition-all duration-1000 ease-out [.slide-in-view_&]:opacity-100 delay-[1200ms]")}
        "虚空 — The Void"]])))
