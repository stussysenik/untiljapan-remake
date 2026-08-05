(ns untiljapan.subs
  (:require [re-frame.core :as rf]))

(rf/reg-sub
 :active-slide
 (fn [db _] (:active-slide db)))

(rf/reg-sub
 :slides
 (fn [db _] (:slides db)))

(rf/reg-sub
 :slide-count
 (fn [db _] (count (:slides db))))

(rf/reg-sub
 :active-slide-index
 (fn [db _]
   (let [slides (:slides db)
         active (:active-slide db)]
     (or (->> slides
              (map-indexed (fn [i s] [i (:id s)]))
              (some (fn [[i id]] (when (= id active) i))))
         0))))

(rf/reg-sub
 :newsletter
 (fn [db _] (:newsletter db)))

(rf/reg-sub
 :newsletter-status
 (fn [db _] (get-in db [:newsletter :status])))

(rf/reg-sub
 :audio-state
 (fn [db _] (:audio db)))

(rf/reg-sub
 :audio-playing?
 (fn [db _] (get-in db [:audio :playing?])))

(rf/reg-sub
 :theme
 (fn [db _] (:theme db)))

(rf/reg-sub
 :color-mode
 (fn [db _] (:color-mode db)))

(rf/reg-sub
 :pitch-panel
 (fn [db _] (:pitch-panel db)))

(rf/reg-sub
 :transition
 (fn [db _] (:transition db)))

(rf/reg-sub
 :remix?
 (fn [db _] (:remix? db)))

