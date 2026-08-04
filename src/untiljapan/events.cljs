(ns untiljapan.events
  (:require [re-frame.core :as rf]
            [untiljapan.db :as db]
            [untiljapan.audio :as audio]))

(defn- index-of-slide [slides id]
  (->> slides
       (map-indexed (fn [i s] [i (:id s)]))
       (some (fn [[i sid]] (when (= sid id) i)))))

(rf/reg-fx
 :theme/set-class
 (fn [theme]
   (if (= theme :dark)
     (.add (.-classList (.-documentElement js/document)) "dark")
     (.remove (.-classList (.-documentElement js/document)) "dark"))))

(rf/reg-event-fx
 :initialize-db
 (fn [_ _]
   {:db db/default-db
    :fx [[:theme/set-class (:theme db/default-db)]]}))

(rf/reg-event-fx
 :theme/toggle
 (fn [{:keys [db]} _]
   (let [new-theme (if (= (:theme db) :dark) :light :dark)]
     {:db (assoc db :theme new-theme)
      :fx [[:theme/set-class new-theme]]})))

;; --- carousel ---

(rf/reg-event-db
 :set-active-slide
 (fn [db [_ id]]
   (assoc db :active-slide id)))

(rf/reg-fx
 :carousel/scroll-to
 (fn [idx]
   (when-let [el (.getElementById js/document "carousel")]
     (.scrollTo el #js {:left (* idx (.-clientWidth el)) :behavior "smooth"}))))

(rf/reg-event-fx
 :carousel/go-to
 (fn [{:keys [db]} [_ id]]
   (when-let [idx (index-of-slide (:slides db) id)]
     {:fx [[:carousel/scroll-to idx]]})))

(defn- neighbor-index [db dir]
  (let [idx (or (index-of-slide (:slides db) (:active-slide db)) 0)
        n   (count (:slides db))]
    (max 0 (min (dec n) (+ idx dir)))))

(rf/reg-event-fx
 :carousel/next
 (fn [{:keys [db]} _]
   {:fx [[:carousel/scroll-to (neighbor-index db 1)]]}))

(rf/reg-event-fx
 :carousel/prev
 (fn [{:keys [db]} _]
   {:fx [[:carousel/scroll-to (neighbor-index db -1)]]}))

;; --- newsletter ---

(rf/reg-event-db
 :newsletter/email-changed
 (fn [db [_ email]]
   (assoc-in db [:newsletter :email] email)))

(rf/reg-event-fx
 :newsletter/submit
 (fn [{:keys [db]} _]
   {:db             (assoc-in db [:newsletter :status] :loading)
    :dispatch-later [{:ms 1000 :dispatch [:newsletter/submit-success]}]}))

(rf/reg-event-db
 :newsletter/submit-success
 (fn [db _]
   (assoc-in db [:newsletter :status] :success)))

(rf/reg-event-db
 :newsletter/reset
 (fn [db _]
   (-> db
       (assoc-in [:newsletter :status] :idle)
       (assoc-in [:newsletter :email] ""))))

;; --- audio ---

(rf/reg-fx
 :audio/engine-toggle
 (fn [[playing? volume]]
   (if playing?
     (audio/start! volume)
     (audio/stop!))))

(rf/reg-event-fx
 :audio/toggle
 (fn [{:keys [db]} _]
   (let [playing? (not (get-in db [:audio :playing?]))]
     {:db (assoc-in db [:audio :playing?] playing?)
      :fx [[:audio/engine-toggle [playing? (get-in db [:audio :volume])]]]})))

(rf/reg-fx
 :audio/engine-volume
 (fn [v] (audio/set-volume! v)))

(rf/reg-event-fx
 :audio/set-volume
 (fn [{:keys [db]} [_ v]]
   {:db (assoc-in db [:audio :volume] v)
    :fx [[:audio/engine-volume v]]}))
