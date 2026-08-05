(ns untiljapan.slides.music
  (:require [re-frame.core :as rf]
            [untiljapan.components.atoms :as atoms]
            [untiljapan.components.molecules :as mol]))

;; Slide II — the catalog. Four records on the 12-column grid, one
;; column each; the system meta reads as a footer rule, not a float.

(def slide-layers
  {:layout      "relative w-full h-full overflow-hidden"
   :aesthetic   "bg-base text-content"
   :interactive ""})

(defn slide-music []
  (let [remix? (rf/subscribe [:remix?])]
    (fn []
      (let [album-list (if @remix? mol/remixed-albums mol/real-albums)]
        [:section {:data-slide "music"
                   :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers))}
         [:div {:class (atoms/cx (str "relative z-10 w-full h-full flex flex-col justify-center pt-24 pb-20 md:pt-32 md:pb-24 " (:edge atoms/grid)))}
          [:div {:class "flex items-end justify-between mb-10 md:mb-14"}
           [:h2 {:class (atoms/cx "font-serif text-4xl md:text-5xl tracking-widest uppercase opacity-0 translate-y-8 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-100")} 
            (if @remix? "I / UJ-REMIX" "I / UJ-CATALOG")]
           [:p {:class (atoms/cx "hidden md:block font-mono text-[9px] tracking-[0.25em] text-content/40 opacity-0 transition-all duration-1000 ease-out [.slide-in-view_&]:opacity-100 delay-300")} 
            (if @remix? "UJ DISC DECK · REMIXED" "UJ DISC DECK · v2·VI")]]
          [:div {:class "grid grid-cols-12 gap-x-3 md:gap-x-8 gap-y-10"}
           (doall
            (map-indexed
             (fn [i {:keys [id] :as album}]
               ^{:key id}
               [:div {:class (atoms/cx "col-span-12 sm:col-span-6 lg:col-span-3 opacity-0 translate-y-12 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0")
                      :style {:transition-delay (str (+ 300 (* i 150)) "ms")}}
                [mol/album-card {:album album}]])
             album-list))]
          [:div {:class "mt-10 md:mt-14 border-t border-content/10 pt-4 flex flex-wrap justify-between gap-4 font-mono text-[8px] tracking-[0.25em] text-content/30 uppercase opacity-0 transition-all duration-1000 ease-out [.slide-in-view_&]:opacity-100 delay-900"}
           [:span "UJ DISC DECK · TOKYO ◉"]
           [:span "STEREO · φ"]]]]))))
