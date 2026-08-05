(ns untiljapan.db)

(def slides
  [{:id :hero}
   {:id :music}
   {:id :newsletter}
   {:id :visualizer}])

(def default-db
  {:active-slide :hero
   :slides       slides
   :theme        :dark
   :color-mode   :mono ; :mono (silent luxury) or :chroma (psychedelic clean)
   :remix?       false
   :newsletter   {:status :idle
                  :email  ""}
   :audio        {:playing? false
                  :volume   0.6}
   :transition   {:status :idle ; :idle, :switching, :resolving
                  :from   nil
                  :to     nil}
   :pitch-panel  {:visible?    false ; the review rail lives outside the page
                  :animations? true
                  :grid-lines? true
                  :hero?       true
                  :music?      true
                  :newsletter? true
                  :visualizer? true}})
