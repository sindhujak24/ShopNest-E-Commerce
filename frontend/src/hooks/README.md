# Catalog hook

[useProductPage](useProductPage.js) fetches a page of products for the selected keyword, category and page number. It returns loading, data or error state. When the criteria change, its effect ignores late responses from the previous request. Changing the revision value requests the page again.
