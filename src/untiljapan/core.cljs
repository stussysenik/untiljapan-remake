(ns untiljapan.core
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]
            [re-frame.core :as rf]
            [untiljapan.events]
            [untiljapan.subs]
            [untiljapan.components.atoms :as atoms]
            [untiljapan.components.molecules :as mol]
            [untiljapan.cursor :as cursor]
            [untiljapan.texture :as texture]
            [untiljapan.palette :as palette]
            [untiljapan.slides.hero :as hero]
            [untiljapan.slides.music :as music]
            [untiljapan.slides.newsletter :as newsletter]
            [untiljapan.slides.visualizer :as visualizer]
            [untiljapan.audio :as audio]
            [untiljapan.deck :as deck]))

(defonce ^:private key-handler (atom nil))
(defonce ^:private wheel-handler (atom nil))
(defonce ^:private last-wheel-time (atom 0))
(defonce ^:private drag-node (atom nil))
(defonce ^:private drag-state (atom nil))
(defonce ^:private transition-status (atom :idle))

;; ── standing requirements (committee pass, vII) ─────────────────
;; 1. The frame is locked at 100vw × 100vh. It is read, never scrolled.
;;    No element may imply or require scrolling.
;; 2. Every element occupies one cell of the 12-column grid or one
;;    named chrome slot. No element is placed twice. No overlaps.
;; 3. Layers are strictly ordered: atmosphere < content < chrome <
;;    transition. Nothing outside the page frame may render inside it.
;; 4. The review rail is outside the experience: zero footprint when
;;    closed, a flex sibling when open. It is never a layer over the art.
;; 5. Numerals are roman or glyph; raw digits appear only in data, not
;;    in rendered copy.
;; 6. All motion shares one clock and one easing family. Timing is
;;    framerate-independent; nothing is left to browser defaults.
;; 7. Every string, class and effect has a stated purpose. Nothing is
;;    decorative by accident.

(defn- on-keydown [e]
  (case (.-key e)
    ("ArrowRight" "ArrowDown" "PageDown") (rf/dispatch [:carousel/next])
    ("ArrowLeft" "ArrowUp" "PageUp") (rf/dispatch [:carousel/prev])
    nil))

(defn- on-pointer-down [e]
  (when-let [node @drag-node]
    (when (and (= @transition-status :idle)
               (not (some-> e .-target (.closest "button, input, a, label, [data-cursor]"))))
      (reset! drag-state {:id          (.-pointerId e)
                          :start-x     (.-clientX e)
                          :start-y     (.-clientY e)
                          :last-x      (.-clientX e)
                          :last-t      (.now js/performance)
                          :last-ddx    0
                          :last-dt     1
                          :following?  false}))))

(defn- on-pointer-move [e]
  (when-let [st @drag-state]
    (when (= (:id st) (.-pointerId e))
      (let [now (.now js/performance)
            dx  (- (.-clientX e) (:start-x st))
            dy  (- (.-clientY e) (:start-y st))]
        (cond
          (:following? st)
          (do (when (and (> (js/Math.abs dx) (js/Math.abs dy))
                         (>= (js/Math.abs dx) 8))
                (when-let [node @drag-node]
                  (.setProperty (.-style node) "--drag-x"
                                (str (js/Math.max -160 (js/Math.min 160 dx)) "px")))
                (swap! drag-state assoc
                       :last-ddx (- (.-clientX e) (:last-x st))
                       :last-dt  (js/Math.max 1 (- now (:last-t st)))
                       :last-x   (.-clientX e)
                       :last-t   now)))

          (and (> (js/Math.abs dx) 8)
               (> (js/Math.abs dx) (js/Math.abs dy)))
          (do (when-let [node @drag-node]
                (.add (.-classList node) "deck-dragging")
                (.setProperty (.-style node) "--drag-x"
                              (str (js/Math.max -160 (js/Math.min 160 dx)) "px")))
              (swap! drag-state assoc
                     :following? true
                     :last-x (.-clientX e)
                     :last-t now))

          :else nil)))))

(defn- on-pointer-end [e]
  (when-let [st @drag-state]
    (when (= (:id st) (.-pointerId e))
      (let [dx  (- (.-clientX e) (:start-x st))
            vel (/ (:last-ddx st) (:last-dt st))
            dir (if (> (js/Math.abs dx) 40)
                  (if (pos? dx) :prev :next)
                  (if (pos? vel) :prev :next))]
        (when-let [node @drag-node]
          (.remove (.-classList node) "deck-dragging")
          (.add (.-classList node) "deck-settle")
          (js/setTimeout (fn []
                           (when @drag-node
                             (.remove (.-classList @drag-node) "deck-settle")))
                         500)
          (.setProperty (.-style node) "--drag-x" "0px"))
        (when (or (> (js/Math.abs dx) 40)
                  (> (js/Math.abs vel) 0.45))
          (rf/dispatch (if (= dir :next) [:carousel/next] [:carousel/prev])))
        (reset! drag-state nil)))))

(defn- handle-wheel [e]
  (let [now (.now js/performance)
        delta (.-deltaY e)]
    (when (and (> (js/Math.abs delta) 25)
               (> (- now @last-wheel-time) 1400))
      (reset! last-wheel-time now)
      (.preventDefault e)
      (if (> delta 0)
        (rf/dispatch [:carousel/next])
        (rf/dispatch [:carousel/prev])))))

;; --- Decay Transition Overlay ---
;; Silent luxury: one word, one rule, one line of motion. The deck
;; does not narrate its own compilation; it decays and resolves.
(defn compiler-switch-overlay []
  (let [progress (r/atom 0)
        timer (atom nil)]
    (r/create-class
     {:component-did-mount
      (fn []
        (reset! timer (js/setInterval #(swap! progress (fn [p] (min 100 (inc p)))) 30)))
      :component-will-unmount
      (fn []
        (when @timer
          (js/clearInterval @timer)
          (reset! timer nil)))
      :reagent-render
      (fn []
        [:div {:class "absolute inset-0 z-[100] bg-base flex flex-col items-center justify-center gap-8 crt-effect"}
         [:div {:class "w-48 h-px bg-content/20 relative overflow-hidden"}
          [:div {:class "h-full bg-brand transition-all duration-300"
                 :style {:width (str @progress "%")}}]]
         [:div {:class "font-mono text-[9px] tracking-[0.3em] text-content/35"}
          "UNTILJAPAN · v2·VI · CXLII LOC"]])})))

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
                    (set! (.-fillStyle ctx) (str "rgba(" (palette/accent-rgb) ", " (min 0.7 (* (:alpha p) alpha-boost)) ")"))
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
        [:canvas {:class "absolute inset-0 w-full h-full pointer-events-none z-0 opacity-30 bg-transparent"}])})))

;; --- Bottom chrome cell: navigation arrows + REC / tape-counter ---
;; One slot, bottom-right, clear of the counter (bottom-left) and the
;; progress baseline. The arrows are the deck's page-turn affordance:
;; disabled at the ends, nothing overlapping, nothing guessing.
(defn bottom-console []
  (let [tick (r/atom 0)
        timer (atom nil)
        idx (rf/subscribe [:active-slide-index])
        count (rf/subscribe [:slide-count])
        audio (rf/subscribe [:audio-state])
        remix? (rf/subscribe [:remix?])]
    (r/create-class
     {:component-did-mount
      (fn []
        (reset! timer (js/setInterval #(swap! tick inc) 1000)))
      :component-will-unmount
      (fn []
        (when @timer (js/clearInterval @timer) (reset! timer nil)))
      :reagent-render
      (fn []
        (let [{:keys [playing? volume]} @audio]
          [:div {:class (atoms/cx (str "absolute bottom-0 inset-x-0 h-16 md:h-20 hw-console "
                                       "flex items-center justify-between px-6 md:px-12 z-50 select-none")
                                  (:chrome atoms/layer))}
           ;; Progress line on the top border of the console bar
           [mol/progress-bar]
           
           ;; ── LEFT SLOT: roman slide counter with catalog tag ──
           [:div {:class "flex items-center gap-3.5"}
            [:div {:class "flex items-end gap-1 font-serif text-content leading-none"}
             [:span {:class "text-2xl font-semibold"} (atoms/roman (inc @idx))]
             [:span {:class "text-[10px] text-content/40 mb-0.5"} (str "/ " (atoms/roman @count))]]
            [:span {:class "hidden sm:inline w-px h-3 bg-content/15"}]
            [:span {:class "hidden sm:inline font-mono text-[9px] tracking-[0.25em] text-content/30 uppercase"}
             (nth deck/console-tags @idx "UJ-SYS-DECK")]]
           
           ;; ── CENTER SLOT: hardware controls (Prev · Play/Pause · Next · Remix) ──
           [:div {:class "flex items-center gap-2"}
            ;; Rewind/Prev Button
            [:button {:class "w-8 h-8 rounded hw-button text-[10px] text-content"
                      :disabled (zero? @idx)
                      :on-click #(rf/dispatch [:carousel/prev])
                      :data-cursor "link"
                      :aria-label "previous"}
             "◄◄"]
            
            ;; Play/Pause hardware toggle
            [:button {:class (atoms/cx "w-10 h-8 rounded hw-button text-xs"
                                       (when playing? "hw-button-active"))
                      :on-click #(rf/dispatch [:audio/toggle])
                      :data-cursor "link"
                      :aria-label "toggle audio"}
             (if playing? "⏸" "▶")]
            
            ;; Fast-Forward/Next Button
            [:button {:class "w-8 h-8 rounded hw-button text-[10px] text-content"
                      :disabled (= @idx (dec @count))
                      :on-click #(rf/dispatch [:carousel/next])
                      :data-cursor "link"
                      :aria-label "next"}
             "►►"]
            
            ;; Remix Mode Toggler
            [:button {:class (atoms/cx "w-10 h-8 rounded hw-button text-[8px] font-mono tracking-widest font-bold"
                                       (when @remix? "hw-button-active"))
                      :on-click #(rf/dispatch [:remix/toggle])
                      :data-cursor "link"
                      :aria-label "toggle remix mode"}
             "RMX"]]
           
           ;; ── RIGHT SLOT: hardware indicators (REC Light · Volume · Levels Bar) ──
           [:div {:class "flex items-center gap-4 font-mono text-[9px] tracking-[0.2em] text-content/40"}
            ;; REC Indicator
            [:span {:class "flex items-center gap-1.5"}
             [:span {:class (atoms/cx "w-1.5 h-1.5 rounded-full transition-all duration-300"
                                      (if playing? "bg-brand animate-pulse" "bg-content/20"))}]
             "REC"]
            [:span {:class "w-px h-3 bg-content/15"}]
            
            ;; Volume Slider
            [:div {:class "hidden md:flex items-center gap-2"}
             [:span "VOL"]
             [:input {:class "volume w-16 pointer-events-auto"
                      :type "range" :min 0 :max 1 :step 0.05 :value volume
                      :on-change #(rf/dispatch [:audio/set-volume (js/parseFloat (.. % -target -value))])}]]
            [:span {:class "hidden md:inline w-px h-3 bg-content/15"}]
            
            ;; Levels Meter (Reactively bouncing to sound bands, or rolling ticks if idle)
            [:span {:class "tabular-nums text-content/30"}
             (let [spec (when playing? (audio/spectrum!))
                   lvl (if spec (int (* (:level spec) 8)) (mod @tick 9))]
               (atoms/ticks lvl 8))]]]))})))

;; --- Carousel Slide Wrapper ---
(defn carousel []
  (let [active-slide (rf/subscribe [:active-slide])
        transition (rf/subscribe [:transition])
        panel (rf/subscribe [:pitch-panel])]
    (r/create-class
     {:component-did-mount
      (fn [this]
        (reset! drag-node (rdom/dom-node this))
        (let [wf (fn [e] (handle-wheel e))]
          (reset! wheel-handler wf)
          (js/window.addEventListener "wheel" wf #js {:passive false}))
        (let [kf (fn [e] (on-keydown e))]
          (reset! key-handler kf)
          (js/window.addEventListener "keydown" kf))
        (js/window.addEventListener "pointerdown" on-pointer-down)
        (js/window.addEventListener "pointermove" on-pointer-move)
        (js/window.addEventListener "pointerup" on-pointer-end)
        (js/window.addEventListener "pointercancel" on-pointer-end))
      :component-will-unmount
      (fn []
        (reset! drag-node nil)
        (reset! drag-state nil)
        (js/window.removeEventListener "pointerdown" on-pointer-down)
        (js/window.removeEventListener "pointermove" on-pointer-move)
        (js/window.removeEventListener "pointerup" on-pointer-end)
        (js/window.removeEventListener "pointercancel" on-pointer-end)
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
          (reset! transition-status status)
          [:div {:id "carousel"
                 :class (atoms/cx "relative w-full h-full overflow-hidden bg-base"
                                  (:content atoms/layer))}
           
           ;; Display the current slide
           [:div {:class (atoms/cx "w-full h-full slide-in-view deck-follow"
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
        [:div {:class (atoms/cx "absolute inset-0 pointer-events-none precision-grid"
                                (:atmosphere atoms/layer))}]))))

(defn app []
  (let [panel (rf/subscribe [:pitch-panel])]
    (fn []
      [:div {:class (atoms/cx "relative flex h-screen w-screen overflow-hidden bg-base select-none"
                             (when-not (:animations? @panel) "[*]:!transition-none [*]:!duration-0 [*]:!animate-none"))}

       ;; ── PAGE: the experience (owns its own pixels, flex-1) ─────────────
       ;; layers: atmosphere < content < chrome < transition
       [:div {:class "relative flex-1 h-screen overflow-hidden crt-effect"}
        [:div {:class "analog-noise"}]
        [:div {:class "vhs-tracking-bar"}]
        [lofi-memory-ballet]
        [precision-grid]
        [texture/texture-layer]
        [bottom-console]
        [mol/nav-bar]
        [carousel]]

       ;; ── RAIL: review panel, sibling of the page (outside the experience) ──
       [mol/review-panel]

       ;; pointer memory (viewport-level, covers page + rail)
       [cursor/cursor-layer]])))

(defn ^:dev/after-load mount-root []
  (rf/clear-subscription-cache!)
  (rdom/render [app] (.getElementById js/document "app")))

(defn init! []
  (rf/dispatch-sync [:initialize-db])
  (mount-root))
