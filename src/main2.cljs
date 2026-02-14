(ns my-app.main
  (:require ["genosdb" :refer [gdb]]
            ["squint-cljs/core.js" :refer [str]]))

(defn render-graph [display id value action]
  (cond
    (= action "removed")
    (when-let [el (.getElementById js/document (str "node-" id))]
      (.remove el))

    :else
    (let [existing (.getElementById js/document (str "node-" id))
          div (or existing (js/document.createElement "div"))]
      (set! (.-id div) (str "node-" id))
      (set! (.-innerText div) (str "Node: " id " - Val: " (.-val value)))
      (when-not existing
        (.appendChild display div)))))

(defn ^:async init! []
  (let [db (js/await (gdb "my-mesh"))
        btn (js/document.getElementById "add-node")
        display (js/document.getElementById "graph-display")]

    ;; Show the button once connected
    (set! (.-display (.-style btn)) "block")
    (set! (.-innerText (js/document.querySelector "h1")) "Sovereign Mesh Active")

    ;; Listen for real-time updates via reactive db.map
    (js/await
     (.map db
           (fn [{:keys [id value action]}]
             (render-graph display id value action))))

    ;; Add node logic
    (.addEventListener btn "click"
                       (fn []
                         (.put db #js {:val (js/Math.random)})))))

(init!)

;; Tells Vite that this module can handle its own updates
(when js/import.meta.hot
  (.accept js/import.meta.hot (fn [new-module]
                                ;; Optional: logic to run after the code updates
                                (js/console.log "Hot reload complete!"))))
