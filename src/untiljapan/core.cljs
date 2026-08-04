(ns untiljapan.core
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]
            [clojure.string :as str]))

;; --- UTILITY: CSS Layer Compiler ---
;; Allows us to merge our structural layers cleanly
(defn cx [& classes]
  (str/join " " (remove empty? classes)))

;; --- COMPONENT CSS LAYERS ---

(def nav-layers
  {:layout      "fixed top-0 w-full z-50 flex justify-between items-center px-10 py-6"
   :aesthetic   "mix-blend-difference text-silentwhite font-serif tracking-widest uppercase text-2xl"
   :interactive "cursor-pointer"})

(def nav-link-layers
  {:layout      ""
   :aesthetic   "text-sm tracking-widest uppercase"
   :interactive "cursor-pointer hover:text-brand transition-colors duration-300"})

(def slide-base-layers
  {:layout      "relative w-screen h-screen flex flex-col items-center justify-center shrink-0 snap-center"
   :aesthetic   ""
   :interactive ""})

(def album-card-layers
  {:layout      "relative w-80 h-80 md:w-96 md:h-96 shrink-0 snap-center overflow-hidden"
   :aesthetic   "bg-gray-200"
   :interactive "group cursor-pointer"})

;; --- COMPONENTS ---

(defn nav-bar []
  [:nav {:class (cx (:layout nav-layers) (:aesthetic nav-layers) (:interactive nav-layers))}
   [:div "UntilJapan"]
   [:div {:class (cx "flex gap-8")}
    [:a {:class (cx (:aesthetic nav-link-layers) (:interactive nav-link-layers))} "Music"]
    [:a {:class (cx (:aesthetic nav-link-layers) (:interactive nav-link-layers))} "Tour"]
    [:a {:class (cx (:aesthetic nav-link-layers) (:interactive nav-link-layers))} "Store"]]])

(defn slide-hero []
  [:section {:class (cx (:layout slide-base-layers) "bg-silentblack")}
   [:div {:class (cx "absolute inset-0 bg-center bg-cover")
          :style {:background-image "url('https://www.untiljapan.xyz/wp-content/uploads/sites/2789/2025/09/artwork-440x440-1-compressed.jpg')"
                  :filter "grayscale(100%) contrast(120%) opacity(40%)"}}]
   [:div {:class (cx "z-10 text-center")}
    [:h1 {:class (cx "text-8xl md:text-9xl font-serif tracking-tighter uppercase text-silentwhite mb-4")} "UntilJapan"]
    [:p {:class (cx "text-xl md:text-2xl font-sans tracking-widest text-gray-300 font-light")} "GENRE-DEFYING SOUND"]]])

(defn slide-music []
  [:section {:class (cx (:layout slide-base-layers) "bg-silentwhite text-silentblack")}
   [:h2 {:class (cx "text-5xl font-serif mb-16 tracking-widest uppercase")} "Discography"]
   [:div {:class (cx "flex gap-12 overflow-x-auto w-full px-20 py-10 scrollbar-hide snap-x snap-mandatory")}
    (for [{:keys [id title year]} [{:id 1 :title "SAFE TRAVELS" :year "2024"}
                                   {:id 2 :title "KNOWING" :year "2023"}
                                   {:id 3 :title "UNTIL THEN" :year "2022"}
                                   {:id 4 :title "DARK DAYS" :year "2021"}]]
      ^{:key id}
      [:div {:class (cx (:layout album-card-layers) (:aesthetic album-card-layers) (:interactive album-card-layers))}
       ;; Overlay
       [:div {:class (cx "absolute inset-0 bg-black z-10"
                         "opacity-0 group-hover:opacity-20 transition-opacity duration-500")}]
       ;; Text Content
       [:div {:class (cx "absolute bottom-0 left-0 p-6 z-20"
                         "translate-y-4 group-hover:translate-y-0 transition-transform duration-500")}
        [:h3 {:class (cx "text-2xl font-bold text-silentwhite mb-1")} title]
        [:p {:class (cx "text-sm text-gray-300 tracking-widest")} year]]])]])

(defn slide-newsletter []
  [:section {:class (cx (:layout slide-base-layers) "bg-silentblack")}
   [:div {:class (cx "max-w-2xl w-full px-10 text-center")}
    [:h2 {:class (cx "text-4xl md:text-6xl font-serif mb-6 tracking-widest uppercase text-silentwhite")} "Join the Community"]
    [:p {:class (cx "text-gray-400 mb-12 text-lg font-light")} "Sign up to receive exclusive updates on new music, tours, and merchandise."]
    [:div {:class (cx "flex w-full"
                      "border-b border-gray-600 focus-within:border-brand"
                      "transition-colors duration-500")}
     [:input {:type "email" :placeholder "Enter your email"
              :class (cx "w-full py-4"
                         "bg-transparent outline-none"
                         "text-xl text-silentwhite font-light")}]
     [:button {:class (cx "px-8"
                          "font-bold text-sm tracking-widest uppercase text-silentwhite"
                          "hover:text-brand transition-colors duration-300")} 
      "Subscribe"]]]])

(defn slide-visualizer []
  [:section {:class (cx (:layout slide-base-layers) "bg-black overflow-hidden")}
   [:div {:class (cx "absolute w-[150vw] h-[150vh] bg-gradient-to-tr from-brand to-purple-900 opacity-30 blur-3xl"
                     "animate-spin")}]
   [:h2 {:class (cx "z-10 text-6xl font-serif text-silentwhite mix-blend-overlay")} "IMMERSIVE EXPERIENCE"]])

(defn carousel []
  [:div {:class (cx "flex overflow-x-auto overflow-y-hidden w-screen h-screen"
                    "snap-x snap-mandatory scrollbar-hide scroll-smooth")}
   [slide-hero]
   [slide-music]
   [slide-newsletter]
   [slide-visualizer]])

(defn app []
  [:div
   [nav-bar]
   [carousel]])

(defn ^:dev/after-load mount-root []
  (rdom/render [app] (.getElementById js/document "app")))

(defn init! []
  (mount-root))
