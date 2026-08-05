(ns untiljapan.deck)

;; ── deck logic ─────────────────────────────────────────────────
;; Pure, deterministic: the transition state machine, the neighbor
;; index, and the single motion primitive. Kept apart from re-frame
;; so the committee can verify them with unit tests, not anecdotes.

;; R5 — one easing family, framerate-independent:
;;   pos += (target − pos) · (1 − e^(−λ·dt))
(defn settle [from to lambda dt]
  (+ from (* (- to from) (- 1.0 (js/Math.exp (* (- lambda) dt))))))

(defn neighbor-index [slides active dir]
  (let [idx (or (->> slides
                     (map-indexed (fn [i s] [i (:id s)]))
                     (some (fn [[i id]] (when (= id active) i))))
                0)
        n   (count slides)]
    (max 0 (min (dec n) (+ idx dir)))))

(defn can-navigate? [current transition-status id]
  (and (not= id current)
       (= transition-status :idle)))

;; ── chrome slot contract ────────────────────────────────────────
;; The deck's fixed furniture, declared as named zones on the
;; 12-column grid. Slots on the same row must not intersect; the
;; tests prove it, so the compositing cannot drift silently. The
;; full-bleed texture/backdrop layers are accounted separately in
;; spec/manifest.json.
(def chrome-slots
  [{:id :nav         :row :top     :start 1  :end 13}
   {:id :counter     :row :bottom  :start 1  :end 4}
   {:id :chrome-cell :row :bottom  :start 10 :end 13}
   {:id :progress    :row :baseline :start 1 :end 13}])

(defn slot-overlap? [a b]
  (and (< (:start a) (:end b))
       (< (:start b) (:end a))))

(defn chrome-collisions []
  (for [a chrome-slots
        b chrome-slots
        :when (and (neg? (compare (:id a) (:id b)))
                   (= (:row a) (:row b))
                   (slot-overlap? a b))]
    [(:id a) (:id b)]))

(defn valid-chrome? []
  (empty? (chrome-collisions)))

;; ── console & hardware definitions ─────────────────────────────
(def console-tags
  ["UJ-LP-HERO" "UJ-LP-2024" "UJ-TRN-NODE" "UJ-SYS-VOID"])

(defn clamp-volume [v]
  (max 0.0 (min 1.0 (double v))))

