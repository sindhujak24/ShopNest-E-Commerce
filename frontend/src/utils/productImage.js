// Deterministic per-product photo. Seeded by product id so the same product
// always gets the same image (no re-shuffling on every re-render), without
// needing a real image-upload pipeline for a seeded demo catalog.
export function getProductImageUrl(product, size = 500) {
  const seed = `shopnest-product-${product.id}`;
  return `https://picsum.photos/seed/${seed}/${size}/${size}`;
}
