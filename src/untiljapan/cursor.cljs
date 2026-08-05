(ns untiljapan.cursor
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]
            [re-frame.core :as rf]
            [untiljapan.components.atoms :as atoms]
            [untiljapan.palette :as palette]
            [untiljapan.deck :as deck]))

;; ── pointer memory ─────────────────────────────────────────────
;; The trail is the pointer's memory. One clock drives every node;
;; each node recalls the position of the node before it at its own
;; fixed decay rate, so all motion reads as a single system.
;;
;;   pos += (target − pos) · (1 − e^(−λ·dt))
;;
;; λ is fixed per node — deterministic at any framerate. Geometry:
;; the leader IS the pointer (direct, zero lag — the hand never
;; drifts), halo 36px, six memory samples 4 → 1.5px.
;; The primitive itself lives in untiljapan.deck (R5), one system
;; shared with every other deterministic motion in the deck.
(def pointer-memory
  [{:id :leader :class "w-2 h-2 rounded-full bg-white mix-blend-difference" :ease 1.0}
   {:id :halo   :class "w-9 h-9 rounded-full border border-white/80 mix-blend-difference" :ease 0.45}
   {:id :m1     :class "w-1 h-1 rounded-full bg-brand/70" :ease 0.45}
   {:id :m2     :class "w-1 h-1 rounded-full bg-brand/55" :ease 0.32}
   {:id :m3     :class "w-1 h-1 rounded-full bg-brand/40" :ease 0.22}
   {:id :m4     :class "w-1 h-1 rounded-full bg-brand/28" :ease 0.15}
   {:id :m5     :class "w-1 h-1 rounded-full bg-brand/18" :ease 0.1}
   {:id :m6     :class "w-1 h-1 rounded-full bg-brand/10" :ease 0.07}])

(defn cursor-layer []
  (let [nodes   (atom {})   ; id -> {:el el :x x :y y}
        pointer (atom {:x -100 :y -100 :hover? false})
        last-t  (atom nil)
        raf     (atom nil)
        motion? (atom true)]
    (r/create-class
     {:component-did-mount
      (fn [this]
        (when (.-matches (js/window.matchMedia "(pointer: fine)"))
          (let [host (rdom/dom-node this)]
            (doseq [{:keys [id]} pointer-memory]
              (when-let [el (.querySelector host (str "[data-node=\"" (name id) "\"]"))]
                (swap! nodes assoc id {:el el :x -100 :y -100})))
            (let [move (fn [e]
                         (swap! pointer assoc :x (.-clientX e) :y (.-clientY e)))
                  over (fn [e]
                         (let [t (.. e -target)]
                           (swap! pointer assoc :hover?
                                  (boolean (and t (.closest t "[data-cursor]"))))))
                  out  (fn [_] (swap! pointer assoc :hover? false))]
              (letfn [(frame [t]
                        (let [dt (min 0.05 (/ (- t (or @last-t t)) 1000.0))]
                          (reset! last-t t)
                          (let [p    @pointer
                                gain (if @motion? 1.0 40.0)]
                            (loop [prev-x (:x p) prev-y (:y p) chain pointer-memory]
                              (if-let [[{:keys [id ease]} & rest-chain] (seq chain)]
                                (if-let [{:keys [el x y]} (get @nodes id)]
                                    (let [nx     (if (= id :leader) (:x p) (deck/settle x prev-x (* ease gain) dt))
                                          ny     (if (= id :leader) (:y p) (deck/settle y prev-y (* ease gain) dt))
                                          focus? (and (:hover? p) (or (= id :leader) (= id :halo)))
                                          scale  (if focus? (if (= id :leader) 1.6 0.5) 1.0)]
                                    (swap! nodes assoc id {:el el :x nx :y ny})
                                    (set! (.-transform (.-style el))
                                          (str "translate(" nx "px," ny "px) translate(-50%, -50%) scale(" scale ")"))
                                    (when (= id :halo)
                                      (set! (.-borderColor (.-style el))
                                            (if focus? (str "rgb(" (palette/accent-rgb) ")") "rgba(255, 255, 255, 0.8)")))
                                    (recur nx ny rest-chain))
                                  (recur prev-x prev-y rest-chain))))
                            (reset! raf (js/requestAnimationFrame frame)))))]
                (js/window.addEventListener "mousemove" move #js {:passive true})
                (js/window.addEventListener "mouseover" over #js {:passive true})
                (js/window.addEventListener "mouseout" out #js {:passive true})
                (reset! raf (js/requestAnimationFrame frame)))))))
      :component-will-unmount
      (fn []
        (when @raf
          (js/cancelAnimationFrame @raf)
          (reset! raf nil)))
      :reagent-render
      (fn []
        (let [panel (rf/subscribe [:pitch-panel])]
          (reset! motion? (:animations? @panel))
          [:div {:class "fixed inset-0 z-[10000] pointer-events-none hidden md:block"}
           (doall
            (map (fn [{:keys [id class]}]
                   ^{:key id}
                   [:div {:data-node (name id)
                          :class (atoms/cx "absolute top-0 left-0 will-change-transform" class)}])
                 pointer-memory))]))})))
