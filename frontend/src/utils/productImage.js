const images = {
  "bluetooth headphones": "headphones", "denim jacket": "denim", "wireless mouse": "mouse",
  "usb-c charging cable": "cable", "cotton t-shirt": "tee", "clean code": "book",
};

export const readingDeskProducts = ["Bluetooth Headphones", "Clean Code", "Denim Jacket"];

export function getProductImageUrl(product) {
  const name = (product.name || product.productName || "").trim().toLowerCase();
  return process.env.PUBLIC_URL + "/images/" + (images[name] || "shopnest") + ".webp";
}
