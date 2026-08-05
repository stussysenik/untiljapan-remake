(ns untiljapan.events
  (:require [re-frame.core :as rf]
            [untiljapan.db :as db]
            [untiljapan.deck :as deck]
            [untiljapan.palette :as palette]
            [untiljapan.audio :as audio]))

(rf/reg-fx
 :theme/set-class
 (fn [theme]
   (if (= theme :dark)
     (.add (.-classList (.-documentElement js/document)) "dark")
     (.remove (.-classList (.-documentElement js/document)) "dark"))
   (palette/invalidate!)))

(rf/reg-fx
 :color-mode/set-class
 (fn [mode]
   (if (= mode :chroma)
     (.add (.-classList (.-documentElement js/document)) "chroma")
     (.remove (.-classList (.-documentElement js/document)) "chroma"))
   (palette/invalidate!)))

(rf/reg-event-fx
 :initialize-db
 (fn [_ _]
   {:db db/default-db
    :fx [[:theme/set-class (:theme db/default-db)]
         [:color-mode/set-class (:color-mode db/default-db)]]}))

(rf/reg-event-fx
 :theme/toggle
 (fn [{:keys [db]} _]
   (let [new-theme (if (= (:theme db) :dark) :light :dark)]
     {:db (assoc db :theme new-theme)
      :fx [[:theme/set-class new-theme]]})))

(rf/reg-event-fx
 :color-mode/toggle
 (fn [{:keys [db]} _]
   (let [new-mode (if (= (:color-mode db) :mono) :chroma :mono)]
     {:db (assoc db :color-mode new-mode)
      :fx [[:color-mode/set-class new-mode]]})))

;; --- carousel ---

(rf/reg-fx
 :audio/play-switch-sound
 (fn [_]
   (audio/play-switch-sound!)))

(rf/reg-event-db
 :set-active-slide
 (fn [db [_ id]]
   (assoc db :active-slide id)))

(rf/reg-event-fx
 :carousel/go-to
 (fn [{:keys [db]} [_ id]]
   (let [current-slide (:active-slide db)
         transition-status (get-in db [:transition :status] :idle)]
     (if (deck/can-navigate? current-slide transition-status id)
       {:db (-> db
                (assoc-in [:transition :status] :switching)
                (assoc-in [:transition :from] current-slide)
                (assoc-in [:transition :to] id))
        :fx [[:audio/play-switch-sound nil]]
        :dispatch-later [{:ms 750 :dispatch [:carousel/resolve-navigation id]}]}
       {}))))

(rf/reg-event-fx
 :carousel/resolve-navigation
 (fn [{:keys [db]} [_ id]]
   {:db (-> db
            (assoc :active-slide id)
            (assoc-in [:transition :status] :resolving))
    :dispatch-later [{:ms 450 :dispatch [:carousel/finish-navigation]}]}))

(rf/reg-event-db
 :carousel/finish-navigation
 (fn [db _]
   (assoc-in db [:transition :status] :idle)))

(defn- neighbor-index [db dir]
  (deck/neighbor-index (:slides db) (:active-slide db) dir))

(rf/reg-event-fx
 :carousel/next
 (fn [{:keys [db]} _]
   (let [idx (neighbor-index db 1)
         id  (:id (nth (:slides db) idx))]
     {:dispatch [:carousel/go-to id]})))

(rf/reg-event-fx
 :carousel/prev
 (fn [{:keys [db]} _]
   (let [idx (neighbor-index db -1)
         id  (:id (nth (:slides db) idx))]
     {:dispatch [:carousel/go-to id]})))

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
   (let [cv (deck/clamp-volume v)]
     {:db (assoc-in db [:audio :volume] cv)
      :fx [[:audio/engine-volume cv]]})))

(rf/reg-event-db
 :pitch-panel/toggle
 (fn [db [_ key]]
   (update-in db [:pitch-panel key] not)))

(rf/reg-event-db
 :remix/toggle
 (fn [db _]
   (update db :remix? not)))

