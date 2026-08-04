(ns untiljapan.slides.hero
  (:require [untiljapan.components.atoms :as atoms]))

(def slide-layers
  {:layout      "relative w-screen h-screen flex flex-col items-center justify-center shrink-0 snap-center overflow-hidden"
   :aesthetic   "bg-silentblack text-silentwhite"
   :interactive ""})

(defn slide-hero []
  [:section {:data-slide "hero"
             :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers))}
   [:div {:class (atoms/cx "absolute inset-0 bg-center bg-cover")
          :style {:background-image "url('https://www.untiljapan.xyz/wp-content/uploads/sites/2789/2025/09/artwork-440x440-1-compressed.jpg')"
                  :filter "grayscale(100%) contrast(120%)"}}]
   [:div {:class (atoms/cx "absolute inset-0 bg-gradient-to-t from-silentblack via-silentblack/30 to-silentblack/70")}]
   [:div {:class (atoms/cx "absolute right-8 md:right-16 top-1/2 -translate-y-1/2 text-silentwhite/25 font-serif text-4xl md:text-6xl [writing-mode:vertical-rl] tracking-[0.4em] select-none")}
    "静かな旅"]
   [:div {:class (atoms/cx "relative z-10 text-center px-6")}
    [:p {:class (atoms/cx "mb-6 text-[10px] md:text-xs tracking-[0.5em] uppercase text-silentwhite/60")} "Tokyo — Genre-Defying Sound"]
    [:h1 {:class (atoms/cx "font-serif text-7xl md:text-[10rem] tracking-tight uppercase text-silentwhite leading-none")} "UntilJapan"]
    [:div {:class (atoms/cx "mt-8 h-px w-24 md:w-40 bg-brand mx-auto")}]
    [:p {:class (atoms/cx "mt-8 text-sm md:text-lg tracking-[0.4em] uppercase text-silentwhite/80 font-light")} "Silent Luxury for Loud Hearts"]]
   [:div {:class (atoms/cx "absolute bottom-8 left-1/2 -translate-x-1/2 flex items-center gap-3 text-silentwhite/50 text-[10px] tracking-[0.4em] uppercase z-10")}
    "Scroll" [:span {:class (atoms/cx "text-brand animate-pulse")} "→"]]])
