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
            [untiljapan.slides.visualizer :as visualizer]))

(def carousel-layers
  {:layout      "flex overflow-x-auto overflow-y-hidden w-screen h-screen snap-x snap-mandatory scrollbar-hide"
   :aesthetic   "bg-silentblack"
   :interactive ""})

(defonce ^:private observer (atom nil))
(defonce ^:private key-handler (atom nil))

(defn- on-keydown [e]
  (case (.-key e)
    ("ArrowRight" "ArrowDown" "PageDown") (rf/dispatch [:carousel/next])
    ("ArrowLeft" "ArrowUp" "PageUp")      (rf/dispatch [:carousel/prev])
    nil))

(defn carousel []
  (r/create-class
   {:component-did-mount
    (fn [this]
      (let [el (rdom/dom-node this)]
        (when (exists? js/IntersectionObserver)
          (let [io (js/IntersectionObserver.
                    (fn [entries _]
                      (doseq [entry entries]
                        (when (.-isIntersecting entry)
                          (rf/dispatch [:set-active-slide
                                        (keyword (.getAttribute (.-target entry) "data-slide"))]))))
                    #js {:root el :threshold 0.6})]
            (reset! observer io)
            (doseq [slide (array-seq (.querySelectorAll el "[data-slide]"))]
              (.observe io slide)))))
      (let [kf (fn [e] (on-keydown e))]
        (reset! key-handler kf)
        (js/addEventListener "keydown" kf)))
    :component-will-unmount
    (fn []
      (when-let [io @observer]
        (.disconnect io)
        (reset! observer nil))
      (when-let [kf @key-handler]
        (js/removeEventListener "keydown" kf)
        (reset! key-handler nil)))
    :reagent-render
    (fn []
      [:div {:id "carousel"
             :class (atoms/cx (:layout carousel-layers) (:aesthetic carousel-layers) (:interactive carousel-layers))}
       [hero/slide-hero]
       [music/slide-music]
       [newsletter/slide-newsletter]
       [visualizer/slide-visualizer]])}))

(defn app []
  [:div
   [mol/nav-bar]
   [carousel]
   [mol/progress-bar]
   [mol/slide-counter]])

(defn ^:dev/after-load mount-root []
  (rf/clear-subscription-cache!)
  (rdom/render [app] (.getElementById js/document "app")))

(defn init! []
  (rf/dispatch-sync [:initialize-db])
  (mount-root))
