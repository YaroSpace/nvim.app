(ns nvim-app.components.pedestal.views.repos-shared
  (:require [nvim-app.components.pedestal.views.assets :refer :all]
            [io.pedestal.http.route :refer [url-for]]
            [clojure.string :as str]))

(defn owner? [user plugin]
  (= (:username user) (:owner plugin)))

(defn admin? [user]
  (= (:role user) "admin"))

(defn can-edit? [user plugin]
  (or (admin? user) (owner? user plugin)))

(defn topic-color [topic]
  (let [colors [["bg-yellow-100" "lsp" "telescope"]
                ["bg-orange-100" "ai" "llm" "lua"]
                ["bg-red-100" "colorscheme" "theme"]
                ["bg-cyan-100" "markdown" "treesitter"]
                ["bg-indigo-100" "config" "dotfiles"]
                ["bg-lime-100" "python" "rust"]
                ["bg-blue-100" "neovim" "nvim"]
                ["bg-purple-100" "vim" "plugin" "terminal"]
                ["bg-blue-100" "-"]]]

    (or (some (fn [[color & topics]]
                (when (some #(str/includes? (str/lower-case topic) %) topics)
                  (format " %s " color)))
              colors)
        " bg-green-100 ")))

(def hx-include "#search-input, #limit-input, #category, #sort, #group")
(def hx-include-with-page (str hx-include ", #current-page"))

(defn date->str [date]
  (first (str/split (str date) #" ")))

(defn number->str [n]
  (str/replace (format "%,d" n) "," " "))

(defn truncate-text [text max-length]
  (if (> (count text) max-length)
    (str (subs text 0 max-length) "...")
    text))

(defn el-with [el opts & body]
  (vec (concat (update el 1 #(merge-with (fn [a b] (str/join " " [a b])) % opts))
               (when body body))))

(defn view-toggle [view]
  (let [full? (or (nil? view) (= "full" view))]
    [:button {:title (if full? "Compact view" "Full view")
              :name "view" :value (if full? "compact" "full")
              :class "p-2 text-brand hover-brand-text hover-brand rounded-lg transition-colors 
                        focus-brand
                        disabled:opacity-50 disabled:cursor-not-allowed"
              :hx-get (url-for :repos-page) :hx-target "#plugins-list" :hx-include hx-include-with-page}
     (if full? (compact-view-icon) (full-view-icon))]))

(defn mode-toggle [mode]
  (let [light?  (or (nil? mode) (= "light" mode))]
    [:button {:title (if light?  "Dark mode" "Light mode")
              :name "mode" :value (if light? "dark" "light")
              :class "p-2 text-brand hover-brand-text hover-brand rounded-lg transition-colors 
                        focus-brand
                        disabled:opacity-50 disabled:cursor-not-allowed"
              :hx-get "/" :hx-target "#plugins-list" :hx-include hx-include-with-page}
     (if light? (dark-mode-icon) (light-mode-icon))]))

(defn watch-button [repo-id repo watched]
  [:button {:title (if watched "Remove from watchlist" "Add to watchlist")
            :name "repo" :value repo :type "button"
            :class (str "repo-watch flex items-center pl-2 space-x-1 cursor-pointer "
                        (if watched "text-blue-500" "text-brand"))
            :hx-put "/user/watch" :hx-target repo-id :hx-include hx-include-with-page
            :hx-select repo-id :hx-swap "outerHTML"}
   (watch-icon)])

(defn save-button [repo-id repo]
  [:button {:id "save-btn" :title "Save" :name "repo" :value repo :type "button"
            :class "flex items-center pl-2 space-x-1 cursor-pointer text-blue-700"
            :hx-put "/repo" :hx-include (str hx-include-with-page ", closest form")
            :hx-select repo-id :hx-target repo-id :hx-swap "outerHTML"}
   (save-icon)])

(defn edit-button [repo-id repo]
  [:button {:title "Edit" :name "edit" :value repo :type "button"
            :class "repo-edit flex items-center pl-2 space-x-1 cursor-pointer text-brand"
            :hx-get (url-for :repos-page) :hx-include hx-include-with-page
            :hx-select repo-id :hx-target repo-id :hx-swap "outerHTML"}
   (edit-icon)])

(defn stars-chart-id [id]
  (str "stars-chart-" id))

(defn stars-chart-trigger
  "Attributes loading the stars chart of repo `id` into its `stars-chart-target` on click."
  [id]
  {:hx-get (url-for :repo-stars :params {:id id :period "week"})
   :hx-target (str "#" (stars-chart-id id))
   :title "Show stars history"})

(defn stars-chart-target [id]
  [:div {:id (stars-chart-id id)}])

(defn star [number icon css title]
  (when (pos? number)
    [:div {:title title :class (str "flex items-center " css)}
     (icon)
     [:span {:class "text-brand-strong"} (number->str number)]]))
