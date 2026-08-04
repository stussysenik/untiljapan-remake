(ns untiljapan.components.molecules
  (:require [re-frame.core :as rf]
            [untiljapan.components.atoms :as atoms]))

;; --- Navigation ---

(def nav-layers
  {:layout      "fixed top-0 inset-x-0 z-50 flex justify-between items-center px-8 md:px-12 py-6 select-none"
   :aesthetic   "mix-blend-difference text-content font-serif tracking-[0.35em] uppercase"
   :interactive ""})

(def nav-wordmark-layers
  {:layout      ""
   :aesthetic   "text-xl"
   :interactive "cursor-pointer hover:text-brand transition-colors duration-300"})

(def nav-link-layers
  {:layout      "relative"
   :aesthetic   "text-[10px] font-sans tracking-[0.3em] uppercase font-light"
   :interactive "cursor-pointer transition-colors duration-300 hover:text-brand"})

(def nav-links
  [{:id :music :label "Discography"}
   {:id :newsletter :label "Community"}
   {:id :visualizer :label "The Void"}])

(defn nav-bar []
  (let [active (rf/subscribe [:active-slide])
        index  (rf/subscribe [:active-slide-index])
        theme  (rf/subscribe [:theme])]
    (fn []
      (let [count 4]
        [:nav {:class (atoms/cx (:layout nav-layers) (:aesthetic nav-layers) (:interactive nav-layers))}
         [:div {:class (atoms/cx (:layout nav-wordmark-layers) (:aesthetic nav-wordmark-layers) (:interactive nav-wordmark-layers))
                :on-click #(rf/dispatch [:carousel/go-to :hero])}
          "UntilJapan"]
         [:div {:class (atoms/cx "flex gap-8 md:gap-12 items-center")}
          (doall
           (for [{:keys [id label]} nav-links]
             (let [active? (= id @active)]
               ^{:key id}
               [:a {:class (atoms/cx (:layout nav-link-layers) (:aesthetic nav-link-layers) (:interactive nav-link-layers))
                    :on-click #(rf/dispatch [:carousel/go-to id])}
                label
                [:span {:class (atoms/cx "absolute -bottom-2 left-0 h-px bg-brand transition-all duration-500"
                                         (if active? "w-full opacity-100" "w-0 opacity-0"))}]])))
          [:span {:class (atoms/cx "text-[10px] text-content/50 tabular-nums ml-2 font-sans")}
           (str "0" (inc @index) " / 0" count)]
          [:button {:class (atoms/cx "ml-4 md:ml-8 text-[9px] tracking-[0.3em] uppercase hover:text-brand transition-colors duration-300")
                    :on-click #(rf/dispatch [:theme/toggle])}
           (if (= @theme :dark) "Light Mode" "Dark Mode")]]]))))

;; --- Progress & Counter ---

(defn progress-bar []
  (let [index (rf/subscribe [:active-slide-index])
        count (rf/subscribe [:slide-count])]
    (fn []
      (let [pct (-> (/ (inc @index) @count) (* 100) int)]
        [:div {:class (atoms/cx "fixed bottom-0 inset-x-0 z-50 h-px bg-content/15")}
         [:div {:class (atoms/cx "h-px bg-brand progress-fill")
                :ref (fn [el]
                       (when el
                         (.setProperty (.-style el) "--progress" (str pct "%"))))}]]))))

(defn slide-counter []
  (let [index (rf/subscribe [:active-slide-index])
        count (rf/subscribe [:slide-count])]
    (fn []
      [:div {:class (atoms/cx "fixed bottom-8 left-8 z-50 flex items-end gap-2 font-serif mix-blend-difference text-content select-none")}
       [:span {:class (atoms/cx "text-2xl tabular-nums")} (str "0" (inc @index))]
       [:span {:class (atoms/cx "text-sm text-content/40 tabular-nums mb-1")} (str "/ 0" @count)]])))

;; --- Album Card ---

(def album-card-layers
  {:layout      "relative aspect-square overflow-hidden flex flex-col justify-between p-6 md:p-8"
   :aesthetic   "bg-base text-content border border-content/10"
   :interactive "group cursor-pointer transition-colors duration-500 hover:border-brand/60"})

(def albums
  [{:id :safe-travels :title "Safe Travels" :year "2024" :tracks 8 :featured? true
    :tint "from-brand/40 via-base to-purple-900/40"}
   {:id :knowing :title "Knowing" :year "2023" :tracks 7 :featured? false
    :tint "from-purple-900/50 via-base to-brand/20"}
   {:id :until-then :title "Until Then" :year "2022" :tracks 9 :featured? false
    :tint "from-base via-brand/10 to-base"}
   {:id :dark-days :title "Dark Days" :year "2021" :tracks 6 :featured? false
    :tint "from-base via-base to-purple-900/60"}])

(defn album-card [{:keys [album]}]
  (let [{:keys [year title tracks featured? tint]} album]
    [:div {:class (atoms/cx (:layout album-card-layers) (:aesthetic album-card-layers) (:interactive album-card-layers))}
     [:div {:class (atoms/cx "absolute inset-0 bg-gradient-to-tr opacity-80" tint)}]
     [:div {:class (atoms/cx "absolute inset-0 bg-base/40 group-hover:bg-base/10 transition-colors duration-700")}]
     [:div {:class (atoms/cx "relative z-10 flex justify-between items-start")}
      [:span {:class (atoms/cx "text-[10px] tracking-[0.3em] text-content/60 tabular-nums")} year]
      (when featured?
        [:span {:class (atoms/cx "text-[9px] tracking-[0.3em] uppercase px-2 py-1 border border-brand text-brand")} "Latest"])]
     [:div {:class (atoms/cx "relative z-10")}
      [:h3 {:class (atoms/cx "font-serif text-2xl md:text-3xl tracking-wide leading-tight")} title]
      [:p {:class (atoms/cx "mt-1 text-[10px] tracking-[0.3em] text-content/50")} (str tracks " Tracks")]
      [:p {:class (atoms/cx "mt-3 text-[10px] tracking-[0.3em] text-brand opacity-0 translate-y-2 group-hover:opacity-100 group-hover:translate-y-0 transition-all duration-500")} "Listen ↗"]]]))

;; --- Newsletter Form ---

(def form-layers
  {:layout      "relative flex items-center w-full"
   :aesthetic   "border-b border-content/20 focus-within:border-brand"
   :interactive "transition-colors duration-500"})

(def input-layers
  {:layout      "w-full py-4 pr-4"
   :aesthetic   "bg-transparent outline-none text-xl text-content font-light"
   :interactive ""})

(def submit-button-layers
  {:layout      "flex items-center gap-3 px-2 py-4"
   :aesthetic   "font-bold text-sm tracking-[0.3em] uppercase text-content"
   :interactive "hover:text-brand transition-colors duration-300"})

(defn newsletter-form []
  (let [newsletter (rf/subscribe [:newsletter])]
    (fn []
      (let [{:keys [status email]} @newsletter]
        (if (= status :success)
          [:div {:class (atoms/cx "text-center")}
           [:p {:class (atoms/cx "font-serif text-3xl md:text-4xl text-content")} "ようこそ — Welcome."]
           [:p {:class (atoms/cx "mt-4 text-content/50 font-light")}
            "You're on the list. First transmissions land soon."]
           [:button {:class (atoms/cx (:layout submit-button-layers) "mx-auto text-content/50 hover:text-brand")
                     :on-click #(rf/dispatch [:newsletter/reset])}
            "Send another"]]
          [:form {:class (atoms/cx (:layout form-layers) (:aesthetic form-layers) (:interactive form-layers))
                  :on-submit (fn [e]
                               (.preventDefault e)
                               (rf/dispatch [:newsletter/submit]))}
           [:input {:type "email"
                    :id "newsletter-email"
                    :name "email"
                    :required true
                    :disabled (= status :loading)
                    :placeholder "Enter your email"
                    :value email
                    :on-change #(rf/dispatch [:newsletter/email-changed (.. % -target -value)])
                    :class (atoms/cx (:layout input-layers) (:aesthetic input-layers)
                                     (if (= status :loading) "opacity-40 pointer-events-none" ""))}]
           [:button {:type "submit"
                     :class (atoms/cx (:layout submit-button-layers)
                                      (:aesthetic submit-button-layers)
                                      (:interactive submit-button-layers)
                                      (case status
                                        :loading "text-content/40 pointer-events-none"
                                        :error   "text-red-400"
                                        ""))}
            (if (= status :loading)
              [:span {:class (atoms/cx "w-4 h-4 border border-content/30 border-t-content rounded-full animate-spin")}]
              "Subscribe")]])))))
