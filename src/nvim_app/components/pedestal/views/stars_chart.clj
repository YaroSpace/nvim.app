(ns nvim-app.components.pedestal.views.stars-chart
  (:require
   [nvim-app.components.pedestal.views.repos-shared :refer [number->str stars-chart-id]]
   [io.pedestal.http.route :refer [url-for]]
   [hiccup2.core :refer [html]])
  (:import
   [java.time.format DateTimeFormatter]
   [java.util Locale]))

(def periods
  {"week" {:label "Weekly" :date-format "d MMM" :css "text-orange-500"}
   "month" {:label "Monthly" :date-format "MMM yyyy" :css "text-red-500"}})

(def chart-size
  {:width 600 :height 160 :top 16 :bottom 20})

(defn format-date [date pattern]
  (.format (.toLocalDate ^java.sql.Date date) (DateTimeFormatter/ofPattern pattern Locale/ENGLISH)))

(defn signed [n]
  (str (when (pos? n) "+") (number->str n)))

(defn bars
  "SVG bars of total stars at the end of each period in `history`, labelled with
   stars gained in the period. The last one (current period) is faded."
  [history period]
  (let [{:keys [width height top bottom]} chart-size
        totals (map #(+ (:stars %) (:gained %)) history)
        hi (max 1 (apply max totals))
        y #(+ top (* (- height top bottom) (/ (- hi %) (double hi))))
        slot (/ width (double (count history)))
        bar-width (min (* 0.7 slot) 40)
        current (dec (count history))]
    [:svg {:viewBox (str "0 0 " width " " height) :class (str "w-full h-auto " (:css (periods period)))}
     [:line {:x1 0 :x2 width :y1 (y 0) :y2 (y 0) :stroke "currentColor" :stroke-opacity 0.3}]
     (map
      (fn [i {:keys [date gained]} total]
        (let [x (* i slot)
              date (format-date date (:date-format (periods period)))]
          [:g
           [:title (str date ": " (number->str total) (if (= 1 total) " star (" " stars (") (signed gained) ")"
                        (when (= i current) " so far"))]
           [:rect {:x (+ x (/ (- slot bar-width) 2)) :width bar-width
                   :y (y total) :height (max 1 (- (y 0) (y total)))
                   :fill "currentColor" :fill-opacity (if (= i current) 0.5 1)}]
           [:text {:x (+ x (/ slot 2)) :y (- (y total) 4)
                   :text-anchor "middle" :font-size 11 :fill "currentColor"}
            (signed gained)]
           [:text {:x (+ x (/ slot 2)) :y (- height 4)
                   :text-anchor "middle" :font-size 11 :class "fill-current text-muted"}
            date]]))
      (range) history totals)]))

(defn period-button [id period active?]
  [:button {:type "button"
            :hx-get (url-for :repo-stars :params {:id id :period period})
            :hx-target (str "#" (stars-chart-id id))
            :class (str "px-2 py-1 rounded "
                        (if active? "border border-brand text-brand-strong" "text-muted hover:text-brand"))}
   (:label (periods period))])

(defn index
  "Panel with a chart of stars gained per `period` for repo `id`."
  [id period history]
  (str
   (html
    [:div {:class "repo-stars-chart mt-4 pt-4 border-t border-subtle"}
     [:div {:class "flex items-center justify-between mb-2 text-sm"}
      [:span {:class "text-secondary"} "Total stars and gained"]
      [:div {:class "flex items-center gap-1"}
       (for [p (keys periods)]
         (period-button id p (= p period)))
       [:button {:type "button" :title "Close" :class "px-2 py-1 text-muted hover:text-brand"
                 :hx-on:click (str "document.getElementById('" (stars-chart-id id) "').innerHTML = ''")}
        "✕"]]]
     (if (seq history)
       (bars history period)
       [:p {:class "text-sm text-muted"} "No history yet, stars are recorded weekly and monthly."])])))
