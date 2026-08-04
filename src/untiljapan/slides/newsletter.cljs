(ns untiljapan.slides.newsletter
  (:require [untiljapan.components.atoms :as atoms]
            [untiljapan.components.molecules :as mol]))

(def slide-layers
  {:layout      "relative w-screen h-screen flex flex-col items-center justify-center shrink-0 snap-center overflow-hidden"
   :aesthetic   "bg-silentblack text-silentwhite"
   :interactive ""})

(defn slide-newsletter []
  [:section {:data-slide "newsletter"
             :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers))}
   [:div {:class (atoms/cx "absolute -top-40 -right-40 w-[30rem] h-[30rem] rounded-full bg-brand/10 blur-3xl")}]
   [:div {:class (atoms/cx "absolute -bottom-40 -left-40 w-[30rem] h-[30rem] rounded-full bg-purple-900/20 blur-3xl")}]
   [:div {:class (atoms/cx "relative z-10 max-w-2xl w-full px-8 text-center")}
    [:p {:class (atoms/cx "mb-8 text-[10px] tracking-[0.5em] uppercase text-brand")} "The Inner Circle"]
    [:h2 {:class (atoms/cx "font-serif text-4xl md:text-6xl mb-6 tracking-widest uppercase text-silentwhite")} "Join the Community"]
    [:p {:class (atoms/cx "text-silentwhite/50 mb-12 text-lg font-light")}
     "Exclusive transmissions on new music, tours and merchandise — straight to your inbox. No noise, only signals."]
    [mol/newsletter-form]]])
