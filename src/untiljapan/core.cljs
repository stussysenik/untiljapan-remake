(ns untiljapan.core
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]
            [re-frame.core :as rf]
            [untiljapan.events]
            [untiljapan.subs]
            [untiljapan.components.atoms :as atoms]
            [untiljapan.components.molecules :as mol]
            [untiljapan.slides.hero :as hero]
            [untiljapan.slides.music :as music]
            [untiljapan.slides.newsletter :as newsletter]
            [untiljapan.slides.visualizer :as visualizer]
            [untiljapan.audio :as audio]))

(defonce ^:private observer (atom nil))
(defonce ^:private key-handler (atom nil))
(defonce ^:private wheel-handler (atom nil))
(defonce ^:private last-wheel-time (atom 0))

(defn- on-keydown [e]
  (case (.-key e)
    ("ArrowRight" "ArrowDown" "PageDown") (rf/dispatch [:carousel/next])
    ("ArrowLeft" "ArrowUp" "PageUp")      (rf/dispatch [:carousel/prev])
    nil))

(defn- handle-wheel [e]
  (let [now (.now js/performance)
        delta (.-deltaY e)]
    (when (and (> (js/Math.abs delta) 25)
               (> (- now @last-wheel-time) 1400)
               (= (:status @(rf/subscribe [:transition])) :idle))
      (reset! last-wheel-time now)
      (.preventDefault e)
      (if (> delta 0)
        (rf/dispatch [:carousel/next])
        (rf/dispatch [:carousel/prev])))))

;; --- VHS Compiler Transition Log Lines ---
(def compiler-lines
  ["[UJ-LINKER] Initializing compile sequence..."
   "[UJ-LINKER] Target: CLJS.CORE / UNTILJAPAN"
   "[AST] parsing namespace 'untiljapan.core'..."
   "[AST] AST generated: 24 nodes, 8 symbols."
   "[IR] translating to LLVM intermediate representation..."
   "[IR] %bass_val = load double, double* %spectrum_ptr"
   "[IR] %mid_val  = load double, double* %mid_ptr"
   "[IR] %vhs_tr   = call i32 @vhs_lock_tracking(double %bass_val)"
   "[IR] %crt_flk  = call void @crt_set_brightness(float 0.98)"
   "[IR] br i1 %vhs_tr, label %switch_slide, label %idle"
   "[IR] switch_slide:"
   "[IR]   %target = call i8* @get_next_slide_ptr()"
   "[IR]   call void @glitch_frame_buffer(i8* %target)"
   "[IR]   ret void"
   "[OPT] running optimization passes..."
   "[OPT]   - dead code elimination: 4 instructions pruned"
   "[OPT]   - strength reduction: converted multiplication"
   "[OPT]   - loop unrolling: optimized visualizer bands"
   "[UJ-LINKER] compiling target architecture x86_64-apple-darwin..."
   "[UJ-LINKER] linking symbols..."
   "[UJ-LINKER] writing public/uno.css..."
   "[UJ-LINKER] compilation successful. Size: 142 LOC."])

;; --- Full-Screen Compiler Transition Switch Overlay ---
(defn compiler-switch-overlay []
  (let [lines-shown (r/atom [])
        tick-count (r/atom 0)
        timer (atom nil)]
    (r/create-class
     {:component-did-mount
      (fn []
        (let [f (fn []
                  (let [tc @tick-count]
                    (if (< tc (count compiler-lines))
                      (do
                        (swap! lines-shown conj (nth compiler-lines tc))
                        (swap! tick-count inc))
                      (js/clearInterval @timer))))]
          (reset! timer (js/setInterval f 22))))
     :component-will-unmount
     (fn []
       (when @timer
         (js/clearInterval @timer)
         (reset! timer nil)))
     :reagent-render
     (fn []
       [:div {:class "fixed inset-0 z-[99999] bg-[#0a0a0a]/96 backdrop-blur-sm flex flex-col justify-between p-12 font-mono text-xs text-[#fb875e] crt-effect crt-flicker"}
        ;; Glowing compiler header
        [:div {:class "flex justify-between items-center border-b border-[#fb875e]/30 pb-4 glow-brand select-none"}
         [:span "UJ-COMPILER DECK v2.6.8"]
         [:span "TRANSITION LOCK: ACTIVE"]]
        
        ;; The scrolling compilation stream
        [:div {:class "flex-1 my-8 overflow-hidden font-mono leading-relaxed select-none text-[#fb875e]/90"}
         (doall
          (map-indexed
           (fn [idx line]
             ^{:key idx}
             [:div {:class (if (= idx (dec (count @lines-shown))) "text-white glow-brand" "")}
              line])
           @lines-shown))]
        
        ;; Progress bar at the bottom
        [:div {:class "border-t border-[#fb875e]/30 pt-4 flex justify-between items-center select-none"}
         [:div {:class "flex items-center gap-4"}
          [:span "COMPILING:"]
          [:div {:class "w-48 h-1.5 bg-[#fb875e]/15 relative"}
           [:div {:class "h-full bg-[#fb875e]"
                  :style {:width (str (int (* (/ @tick-count (count compiler-lines)) 100)) "%")}}]]]
         [:span {:class "glow-brand animate-pulse"} "LINKING TARGET SLIDE..."]]])})))

;; --- Lofi Background Memory Nostalgia Ballet Particles ---
(defn- draw-ballet-particles! [canvas raf-state]
  (let [ctx (.getContext canvas "2d")
        particles (atom (repeatedly 65 (fn []
                                         {:x (rand (.-clientWidth canvas))
                                          :y (rand (.-clientHeight canvas))
                                          :r (+ 1.0 (rand 3.2))
                                          :speed-x (- (rand 0.3) 0.15)
                                          :speed-y (- 0.05 (rand 0.22))
                                          :alpha (+ 0.1 (rand 0.455))})))]
    (letfn [(frame []
              (let [w (.-clientWidth canvas)
                    h (.-clientHeight canvas)
                    dpr (or (.-devicePixelRatio js/window) 1)]
                (when (or (not= (.-width canvas) (* w dpr))
                          (not= (.-height canvas) (* h dpr)))
                  (set! (.-width canvas) (* w dpr))
                  (set! (.-height canvas) (* h dpr))
                  (.scale ctx dpr dpr))

                (.clearRect ctx 0 0 w h)

                (let [spec (when (audio/running?) (audio/spectrum!))
                      bass-boost (if spec (+ 1.0 (* (:bass spec) 2.5)) 1.0)
                      alpha-boost (if spec (+ 1.0 (* (:level spec) 0.8)) 1.0)]
                  (swap! particles
                         (fn [old-particles]
                           (mapv (fn [p]
                                   (let [ny (+ (:y p) (* (:speed-y p) bass-boost))
                                         nx (+ (:x p) (* (:speed-x p) bass-boost))
                                         ny (if (< ny -10) (+ h 10) (if (> ny (+ h 10)) -10 ny))
                                         nx (if (< nx -10) (+ w 10) (if (> nx (+ w 10)) -10 nx))]
                                     (assoc p :x nx :y ny)))
                                 old-particles)))

                  (doseq [p @particles]
                    (set! (.-fillStyle ctx) (str "rgba(251, 135, 94, " (min 0.7 (* (:alpha p) alpha-boost)) ")"))
                    (.beginPath ctx)
                    (.arc ctx (:x p) (:y p) (:r p) 0 (* 2 Math/PI))
                    (.fill ctx))
                  (reset! raf-state (js/requestAnimationFrame frame)))))]
      (frame))))

(defn lofi-memory-ballet []
  (let [raf (atom nil)]
    (r/create-class
     {:component-did-mount
      (fn [this]
        (let [canvas (rdom/dom-node this)]
          (draw-ballet-particles! canvas raf)))
      :component-will-unmount
      (fn []
        (when @raf
          (js/cancelAnimationFrame @raf)
          (reset! raf nil)))
      :reagent-render
      (fn []
        [:canvas {:class "fixed inset-0 w-full h-full pointer-events-none z-0 opacity-30 bg-transparent"}])})))

;; --- VHS Monitor Cam Retro Clock/REC HUD overlay ---
(defn vhs-hud-overlay []
  (let [active-index (rf/subscribe [:active-slide-index])
        time-sec (r/atom 0)
        timer (atom nil)]
    (r/create-class
     {:component-did-mount
      (fn []
        (reset! timer (js/setInterval #(swap! time-sec inc) 1000)))
      :component-will-unmount
      (fn []
        (when @timer (js/clearInterval @timer) (reset! timer nil)))
      :reagent-render
      (fn []
        (let [mins (quot @time-sec 60)
              secs (rem @time-sec 60)
              pad (fn [n] (if (< n 10) (str "0" n) (str n)))
              timecode (str "0:0" mins ":" (pad secs))]
          [:div {:class "fixed inset-0 z-40 pointer-events-none font-mono text-[10px] tracking-[0.25em] text-content/35 px-12 py-10 md:px-20 md:py-12 select-none flex flex-col justify-between"}
           [:div {:class "flex justify-between items-start"}
            [:div {:class "flex items-center gap-2"}
             [:span {:class "w-2 h-2 rounded-full bg-brand animate-pulse"}]
             "UJ-REC"]
            [:div "SP MODE"]]
           [:div {:class "flex justify-between items-end"}
            [:span (str "CH " (inc @active-index))]
            [:span timecode]]]))})))

;; --- Carousel Slide Wrapper ---
(defn carousel []
  (let [active-slide (rf/subscribe [:active-slide])
        transition (rf/subscribe [:transition])
        panel (rf/subscribe [:pitch-panel])]
    (r/create-class
     {:component-did-mount
      (fn [this]
        (let [wf (fn [e] (handle-wheel e))]
          (reset! wheel-handler wf)
          (js/window.addEventListener "wheel" wf #js {:passive false}))
        (let [kf (fn [e] (on-keydown e))]
          (reset! key-handler kf)
          (js/window.addEventListener "keydown" kf)))
      :component-will-unmount
      (fn []
        (when-let [wf @wheel-handler]
          (js/window.removeEventListener "wheel" wf)
          (reset! wheel-handler nil))
        (when-let [kf @key-handler]
          (js/window.removeEventListener "keydown" kf)
          (reset! key-handler nil)))
      :reagent-render
      (fn []
        (let [{:keys [status from to]} @transition
              current-slide (if (= status :switching) from @active-slide)
              resolving? (= status :resolving)]
          [:div {:id "carousel"
                 :class "relative w-screen h-screen overflow-hidden bg-base z-10"}
           
           ;; Display the current slide
           [:div {:class (atoms/cx "w-full h-full slide-in-view"
                                  (when resolving? "slide-active-enter slide-active-enter-done")
                                  (when (= status :switching) "glitching-active"))}
            (case current-slide
              :hero       (when (:hero? @panel) [hero/slide-hero])
              :music      (when (:music? @panel) [music/slide-music])
              :newsletter (when (:newsletter? @panel) [newsletter/slide-newsletter])
              :visualizer (when (:visualizer? @panel) [visualizer/slide-visualizer])
              nil)]
           
           ;; Render compilation/switch overlay
           (when (= status :switching)
             [compiler-switch-overlay])]))})))

(defn precision-grid []
  (let [panel (rf/subscribe [:pitch-panel])]
    (fn []
      (when (:grid-lines? @panel)
        [:div {:class "fixed inset-0 z-0 pointer-events-none"
               :style {:background-image "linear-gradient(to right, rgba(var(--c-fg), 0.04) 1px, transparent 1px), linear-gradient(to bottom, rgba(var(--c-fg), 0.04) 1px, transparent 1px)"
                       :background-size "2.5rem 2.5rem"}}]))))

(defn- update-scroll []
  (let [y (.-scrollY js/window)]
    (.setProperty (.-style (.-documentElement js/document)) "--scroll-y" (str y "px"))))

(defn- update-cursor [e]
  (let [x (.-clientX e)
        y (.-clientY e)]
    (.setProperty (.-style (.-documentElement js/document)) "--cursor-x" (str x "px"))
    (.setProperty (.-style (.-documentElement js/document)) "--cursor-y" (str y "px"))))

(defn global-effects []
  (r/create-class
   {:component-did-mount
    (fn []
      (js/addEventListener "scroll" update-scroll #js {:passive true})
      (js/addEventListener "mousemove" update-cursor #js {:passive true})
      (update-scroll))
   :component-will-unmount
   (fn []
     (js/removeEventListener "scroll" update-scroll)
     (js/removeEventListener "mousemove" update-cursor))
   :reagent-render
   (fn []
     [:div {:class "fixed top-0 left-0 w-8 h-8 rounded-full mix-blend-difference bg-white pointer-events-none z-[10000] hidden md:block will-change-transform"
            :style {:transform "translate(calc(var(--cursor-x, -100px) - 50%), calc(var(--cursor-y, -100px) - 50%))"
                    :transition "transform 0.1s ease-out"}}])}))

(defn app []
  (let [panel (rf/subscribe [:pitch-panel])]
    (fn []
      [:div {:class (atoms/cx "w-screen h-screen overflow-hidden select-none crt-effect"
                             (when-not (:animations? @panel) "[*]:!transition-none [*]:!duration-0 [*]:!animate-none"))}
       
       ;; VHS Analog overlays
       [:div {:class "analog-noise"}]
       [:div {:class "vhs-tracking-bar"}]
       [vhs-hud-overlay]
       
       [lofi-memory-ballet]
       [global-effects]
       [precision-grid]
       [mol/nav-bar]
       [mol/pitch-panel]
       [carousel]
       [mol/progress-bar]
       [mol/slide-counter]])))

(defn ^:dev/after-load mount-root []
  (rf/clear-subscription-cache!)
  (rdom/render [app] (.getElementById js/document "app")))

(defn init! []
  (rf/dispatch-sync [:initialize-db])
  (mount-root))
