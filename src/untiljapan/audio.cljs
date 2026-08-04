(ns untiljapan.audio)

;; Generative ambient engine. Opaque by design (DOP): the imperative audio
;; graph lives here; app-db only mirrors {playing? volume} for the UI.

(defonce ^:private engine (atom nil))

(def band-count 48)

(def ^:private chords
  ;; Am — F — C — G : dreamy indie progression, 4s per chord
  [[110.00 261.63 329.63 659.25]
   [87.31  220.00 261.63 523.25]
   [130.81 196.00 329.63 523.25]
   [98.00  246.94 293.66 587.33]])

(def ^:private chord-dur 4.0)

(defn running? []
  (boolean @engine))

(defn- pad-note! [ctx dest start freq]
  (let [osc (.createOscillator ctx)
        gain (.createGain ctx)
        lfo  (.createOscillator ctx)
        lfo-gain (.createGain ctx)]
    (set! (.-type osc) "sine")
    (set! (.-value (.-frequency osc)) freq)
    (set! (.-type lfo) "sine")
    (set! (.-value (.-frequency lfo)) (/ 1.0 chord-dur))
    (set! (.-value (.-gain lfo-gain)) 0.012)
    (.connect lfo lfo-gain)
    (.connect lfo-gain (.-gain gain))
    (set! (.-value (.-gain gain)) 0.0)
    (.setValueAtTime (.-gain gain) 0.0 start)
    (.linearRampToValueAtTime (.-gain gain) 0.13 (+ start 1.2))
    (.setValueAtTime (.-gain gain) 0.13 (- (+ start chord-dur) 0.8))
    (.linearRampToValueAtTime (.-gain gain) 0.0 (+ start chord-dur))
    (.connect osc gain)
    (.connect gain dest)
    (.start osc start)
    (.start lfo start)
    (.stop osc (+ start chord-dur 0.2))
    (.stop lfo (+ start chord-dur 0.2))))

(defn- sub-note! [ctx dest start freq]
  (let [osc (.createOscillator ctx)
        gain (.createGain ctx)]
    (set! (.-type osc) "triangle")
    (set! (.-value (.-frequency osc)) freq)
    (set! (.-value (.-gain gain)) 0.0)
    (.setValueAtTime (.-gain gain) 0.0 start)
    (.linearRampToValueAtTime (.-gain gain) 0.09 (+ start 0.5))
    (.setValueAtTime (.-gain gain) 0.09 (- (+ start chord-dur) 0.5))
    (.linearRampToValueAtTime (.-gain gain) 0.0 (+ start chord-dur))
    (.connect osc gain)
    (.connect gain dest)
    (.start osc start)
    (.stop osc (+ start chord-dur 0.2))))

(defn- arp-note! [ctx dest start freq]
  (let [osc (.createOscillator ctx)
        gain (.createGain ctx)]
    (set! (.-type osc) "sine")
    (set! (.-value (.-frequency osc)) freq)
    (set! (.-value (.-gain gain)) 0.0)
    (.setValueAtTime (.-gain gain) 0.0 start)
    (.linearRampToValueAtTime (.-gain gain) 0.05 (+ start 0.12))
    (.exponentialRampToValueAtTime (.-gain gain) 0.0001 (+ start 0.85))
    (.connect osc gain)
    (.connect gain dest)
    (.start osc start)
    (.stop osc (+ start 0.95))))

(defn- schedule-chord! [ctx dest t n]
  (let [chord (nth chords (mod n (count chords)))]
    (doseq [freq (take 3 chord)]
      (pad-note! ctx dest t freq))
    (sub-note! ctx dest t (* 0.5 (first chord)))
    (dotimes [k 4]
      (arp-note! ctx dest (+ t (* k 1.0)) (* 2.0 (nth chord k))))))

(defn- tick! [state]
  (let [{:keys [ctx dest next-time loop-index]} state]
    (loop [t next-time
           n loop-index]
      (when (< t (+ (.-currentTime ctx) 1.2))
        (schedule-chord! ctx dest t n)
        (recur (+ t chord-dur) (inc n))))))

(defn start! [volume]
  (when-not @engine
    (let [ctx (or (when (exists? js/AudioContext) (js/AudioContext.))
                  (when (exists? js/webkitAudioContext) (js/webkitAudioContext.)))]
      (when ctx
        (when (= (.-state ctx) "suspended")
          (.resume ctx))
        (let [master   (.createGain ctx)
              analyser (.createAnalyser ctx)]
          (set! (.-fftSize analyser) 2048)
          (set! (.-smoothingTimeConstant analyser) 0.82)
          (.connect master analyser)
          (.connect analyser (.-destination ctx))
          (let [data  (js/Uint8Array. (/ (.-fftSize analyser) 2))
                state {:ctx ctx
                       :dest master
                       :master master
                       :analyser analyser
                       :data data
                       :next-time (+ (.-currentTime ctx) 0.15)
                       :loop-index 0
                       :interval nil}]
            (.setTargetAtTime (.-gain master) volume (.-currentTime ctx) 0.6)
            (reset! engine state)
            (tick! state)
            (swap! engine assoc :interval
                   (js/setInterval (fn [] (tick! @engine)) 1000))))))))

(defn stop! []
  (when-let [{:keys [ctx interval]} @engine]
    (js/clearInterval interval)
    (.close ctx)
    (reset! engine nil)))

(defn set-volume! [v]
  (when-let [{:keys [ctx master]} @engine]
    (.setTargetAtTime (.-gain master) v (.-currentTime ctx) 0.04)))

(defn spectrum! []
  (when-let [{:keys [analyser data]} @engine]
    (.getByteFrequencyData analyser data)
    (let [n      (.-length data)
          bands  (js/Float32Array. band-count)
          band-fn (fn [b]
                    (let [start (int (* b (/ n band-count)))
                          end   (int (* (inc b) (/ n band-count)))]
                      (loop [i start acc 0]
                        (if (< i end)
                          (recur (inc i) (+ acc (aget data i)))
                          (aset bands b (/ acc (- end start) 255.0))))))
          range  (fn [from to step]
                   (let [cnt (max 1 (int (/ (- to from) step)))]
                     (/ (loop [i from acc 0]
                          (if (< i to)
                            (recur (+ i step) (+ acc (aget data i)))
                            acc))
                        cnt 255.0)))]
      (dotimes [b band-count]
        (band-fn b))
      {:bands bands
       :bass  (range 2 24 2)
       :mid   (range 24 128 2)
       :high  (range 128 (min n 600) 4)
       :level (range 0 (min n 512) 2)})))

(defn play-switch-sound! []
  (when-let [{:keys [ctx master]} @engine]
    (let [osc (.createOscillator ctx)
          gain (.createGain ctx)
          now (.-currentTime ctx)]
      (set! (.-type osc) "sine")
      (.setValueAtTime (.-frequency osc) 440.0 now)
      (.exponentialRampToValueAtTime (.-frequency osc) 60.0 (+ now 0.18))
      (set! (.-value (.-gain gain)) 0.0)
      (.setValueAtTime (.-gain gain) 0.0 now)
      (.linearRampToValueAtTime (.-gain gain) 0.07 (+ now 0.02))
      (.exponentialRampToValueAtTime (.-gain gain) 0.0001 (+ now 0.18))
      (.connect osc gain)
      (.connect gain master)
      (.start osc now)
      (.stop osc (+ now 0.2)))))
