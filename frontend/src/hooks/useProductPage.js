import { useEffect, useState } from "react";
import { getProducts } from "../services/productService";

export default function useProductPage(keyword, categoryId, page, revision = 0) {
  const [result, setResult] = useState({ loading: true });
  useEffect(() => {
    let current = true;
    setResult({ loading: true });
    getProducts({ keyword: keyword || undefined, categoryId: categoryId || undefined, page, size: 12 })
      .then(data => { if (current) setResult({ data }); })
      .catch(() => { if (current) setResult({ error: true }); });
    return () => { current = false; };
  }, [keyword, categoryId, page, revision]);
  return result;
}
