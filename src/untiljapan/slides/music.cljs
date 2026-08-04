(ns untiljapan.slides.music
  (:require [untiljapan.components.atoms :as atoms]
            [untiljapan.components.molecules :as mol]))

(def slide-layers
  {:layout      "relative w-screen h-screen flex flex-col items-center justify-center shrink-0 snap-center overflow-hidden"
   :aesthetic   "bg-silentwhite text-silentblack"
   :interactive ""})

(defn slide-music []
  [:section {:data-slide "music"
             :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers))}
   [:div {:class (atoms/cx "w-full max-w-6xl px-8 md:px-12")}
    [:div {:class (atoms/cx "flex items-end justify-between mb-10 md:mb-14")}
     [:h2 {:class (atoms/cx "font-serif text-4xl md:text-6xl tracking-widest uppercase")} "Discography"]
     [:p {:class (atoms/cx "hidden md:block text-[10px] tracking-[0.4em] uppercase text-silentblack/40")} "Four chapters of sound"]]
    [:div {:class (atoms/cx "grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5 md:gap-8")}
     (doall
      (for [{:keys [id] :as album} mol/albums]
        ^{:key id} [mol/album-card {:album album}]))]]])
