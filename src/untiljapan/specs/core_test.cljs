(ns untiljapan.specs.core-test
  (:require [cljs.test :refer-macros [deftest is testing]]
            [untiljapan.components.atoms :as atoms]
            [untiljapan.components.molecules :as mol]
            [untiljapan.deck :as deck]))

;; ── R5 · R3 — numerals and glyphs ────────────────────────────────

(deftest roman-numerals
  (testing "roman table"
    (is (= "I" (atoms/roman 1)))
    (is (= "IV" (atoms/roman 4)))
    (is (= "IX" (atoms/roman 9)))
    (is (= "XL" (atoms/roman 40)))
    (is (= "XC" (atoms/roman 90)))
    (is (= "C" (atoms/roman 100)))
    (is (= "CXLII" (atoms/roman 142)))
    (is (= "VIII" (atoms/roman 8)))
    (is (= "VII" (atoms/roman 7)))
    (is (= "VI" (atoms/roman 6)))
    (is (= "MMXXIV" (atoms/roman 2024)))
    (is (= "MMXXIII" (atoms/roman 2023)))
    (is (= "MMXXII" (atoms/roman 2022)))
    (is (= "MMXXI" (atoms/roman 2021)))
    (is (= "" (atoms/roman 0)))))

(deftest glyph-counts
  (is (= "▮▮▯▯" (atoms/ticks 2 4)))
  (is (= "▯▯▯▯" (atoms/ticks 0 4)))
  (is (= "◉◉◯" (atoms/cells 2 3))))

;; ── R5 — one deterministic easing primitive, framerate-independent ──

(deftest settle-converges
  (testing "larger time constant pulls closer to target"
    (is (> (deck/settle 0 10 1 0.5) (deck/settle 0 10 1 0.05))))
  (testing "two frames of dt equal one frame of 2dt"
    (let [two-frames (deck/settle (deck/settle 0 10 1 0.1) 10 1 0.1)
          one-frame  (deck/settle 0 10 1 0.2)]
      (is (< (js/Math.abs (- two-frames one-frame)) 1e-9))))
  (testing "never overshoots"
    (is (<= (deck/settle 0 10 1 5) 10))))

;; ── R6 — the transition machine has no impossible states ─────────

(deftest navigation-guard
  (is (deck/can-navigate? :hero :idle :music))
  (is (not (deck/can-navigate? :hero :idle :hero)))
  (is (not (deck/can-navigate? :hero :switching :music)))
  (is (not (deck/can-navigate? :hero :resolving :music))))

(deftest neighbor-index-clamps
  (let [slides [{:id :hero} {:id :music} {:id :newsletter} {:id :visualizer}]]
    (testing "forward"
      (is (= 1 (deck/neighbor-index slides :hero 1))))
    (testing "clamps at the end"
      (is (= 3 (deck/neighbor-index slides :visualizer 1))))
    (testing "clamps at the start"
      (is (= 0 (deck/neighbor-index slides :hero -1))))
    (testing "unknown active slides resolve to first"
      (is (= 1 (deck/neighbor-index slides :void 1))))))

;; ── R2 — the chrome slots cannot collide ─────────────────────────

(deftest chrome-slot-contract
  (testing "no two slots on the same row overlap"
    (is (empty? (deck/chrome-collisions))))
  (testing "every slot sits inside the 12-column frame"
    (is (every? (fn [{:keys [start end]}]
                  (and (pos? start) (< start end) (<= end 13)))
                deck/chrome-slots)))
  (testing "the bottom row holds counter and chrome-cell, apart"
    (let [bottom (filter #(= (:row %) :bottom) deck/chrome-slots)]
      (is (= #{:counter :chrome-cell} (set (map :id bottom))))
      (is (not (deck/slot-overlap? (first bottom) (second bottom)))))))

(deftest hardware-first-console
  (testing "console-tags count matches slide count"
    (is (= 4 (count deck/console-tags))))
  (testing "console-tags are uppercase alphanumeric with dashes"
    (is (every? (fn [t] (re-matches #"^[A-Z0-9\-]+$" t))
                deck/console-tags)))
  (testing "volume clamping logic"
    (is (= 0.0 (deck/clamp-volume -0.5)))
    (is (= 1.0 (deck/clamp-volume 1.5)))
    (is (= 0.5 (deck/clamp-volume 0.5)))))

(deftest remix-mode-catalog
  (testing "real albums are correct and match public site listings"
    (is (= 4 (count mol/real-albums)))
    (is (= "dogfood" (:title (first mol/real-albums))))
    (is (= "Child Soldier" (:title (second mol/real-albums))))
    (is (= "BornUnderPunches" (:title (nth mol/real-albums 2))))
    (is (= "trompe l'oeil" (:title (nth mol/real-albums 3)))))
  (testing "remixed albums are the retro-styled creative ones"
    (is (= 4 (count mol/remixed-albums)))
    (is (= "Safe Travels" (:title (first mol/remixed-albums))))
    (is (= "Knowing" (:title (second mol/remixed-albums))))))


