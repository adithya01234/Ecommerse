const API_PRODUCTS = "/api/products";
const API_PAGED = "/api/products/paged";
const API_ORDERS = "/api/orders";
const CART_KEY = "auracart_items";

let products = [];
let activeCategory = "All";
let searchQuery = "";
let currentPage = 0;
let totalPages = 1;
let pageSize = 48;
let cart = loadCart();

const productGrid = document.getElementById("productGrid");
const resultCount = document.getElementById("resultCount");
const activeFilterLabel = document.getElementById("activeFilterLabel");
const pageInfo = document.getElementById("pageInfo");
const prevPageBtn = document.getElementById("prevPageBtn");
const nextPageBtn = document.getElementById("nextPageBtn");
const searchForm = document.getElementById("searchForm");
const searchInput = document.getElementById("searchInput");
const searchCategorySelect = document.getElementById("searchCategorySelect");
const pageSizeSelect = document.getElementById("pageSizeSelect");
const categoryPills = document.getElementById("categoryPills");
const cartCount = document.getElementById("cartCount");
const cartItemsEl = document.getElementById("cartItems");
const cartTotalEl = document.getElementById("cartTotal");
const cartDrawer = document.getElementById("cartDrawer");
const backdrop = document.getElementById("backdrop");
const checkoutForm = document.getElementById("checkoutForm");
const checkoutAlert = document.getElementById("checkoutAlert");
const productModal = document.getElementById("productModal");
const modalBody = document.getElementById("modalBody");

const LEGACY_IMAGE_MAP = {
  "/images/backpack.svg": "/images/carry-gear.jpg",
  "/images/charger.svg": "/images/smart-charger.jpg",
  "/images/desk-lamp.svg": "/images/desk-lamp.jpg",
  "/images/earbuds.svg": "/images/earbuds.jpg",
  "/images/headphones.svg": "/images/headphones.jpg",
  "/images/keyboard.svg": "/images/keyboard.jpg",
  "/images/mouse.svg": "/images/pc-setup.jpg",
  "/images/smarthome.svg": "/images/smart-speaker.jpg",
  "/images/smartwatch.svg": "/images/smartwatch.jpg",
  "/images/speaker.svg": "/images/speaker.jpg",
  "/images/webcam.svg": "/images/projector-cam.jpg",
};

function resolveImageUrl(url) {
  return LEGACY_IMAGE_MAP[url] || url;
}

function loadCart() {
  try {
    const items = JSON.parse(localStorage.getItem(CART_KEY)) || [];
    return items.map((item) => ({ ...item, imageUrl: resolveImageUrl(item.imageUrl) }));
  } catch {
    return [];
  }
}

function saveCart() {
  localStorage.setItem(CART_KEY, JSON.stringify(cart));
  renderCart();
}

function formatPrice(amount) {
  return "$" + Number(amount).toFixed(2);
}

function escapeHtml(text) {
  const div = document.createElement("div");
  div.textContent = text == null ? "" : String(text);
  return div.innerHTML;
}

function pseudoRating(id) {
  const stars = (4 + ((id % 9) * 0.1)).toFixed(1);
  const reviews = 45 + ((id * 37) % 900);
  return { stars, reviews };
}

async function fetchProducts() {
  const params = new URLSearchParams();
  params.set("page", currentPage);
  params.set("size", pageSize);
  if (activeCategory !== "All") params.set("category", activeCategory);
  if (searchQuery.trim()) params.set("search", searchQuery.trim());

  const res = await fetch(`${API_PAGED}?${params}`);
  if (!res.ok) {
    productGrid.innerHTML = `<div class="empty-state">Could not load products from server.</div>`;
    return;
  }

  const pageData = await res.json();
  products = pageData.content || [];
  totalPages = Math.max(pageData.totalPages || 1, 1);

  const startNum = pageData.totalElements === 0 ? 0 : currentPage * pageSize + 1;
  const endNum = currentPage * pageSize + products.length;
  resultCount.textContent = `${startNum}-${endNum} of ${pageData.totalElements} results`;
  activeFilterLabel.textContent = activeCategory === "All" ? "All Departments" : activeCategory;
  pageInfo.textContent = `Page ${currentPage + 1} of ${totalPages}`;
  prevPageBtn.disabled = currentPage <= 0;
  nextPageBtn.disabled = currentPage + 1 >= totalPages;

  renderProducts();
}

function renderProducts() {
  if (products.length === 0) {
    productGrid.innerHTML = `<div class="empty-state">No products match your collection or filter.</div>`;
    return;
  }

  productGrid.innerHTML = products
    .map((p) => {
      const outOfStock = p.stock <= 0;
      const { stars, reviews } = pseudoRating(p.id);
      const mrp = (Number(p.price) * 1.18).toFixed(2);
      return `
        <article class="card">
          <div class="card-img-wrap" onclick="openDetail(${p.id})">
            <span class="tag">${escapeHtml(p.collectionName)}</span>
            <img src="${escapeHtml(p.imageUrl)}" alt="${escapeHtml(p.name)}" />
          </div>
          <div class="card-body">
            ${p.featured ? `<span class="deal-badge">Top Pick Deal</span>` : ""}
            <h3 class="card-title" onclick="openDetail(${p.id})">${escapeHtml(p.name)}</h3>
            <div class="rating-row">
              ★★★★★ <span>${stars} (${reviews})</span>
            </div>
            <div class="price-row">
              <span class="price">${formatPrice(p.price)}</span>
              <span class="list-price">$${mrp}</span>
            </div>
            <div class="prime-line">
              <span class="prime-badge">aura✓</span> FREE Express Delivery
            </div>
            <div class="card-foot">
              <div class="stock-note ${outOfStock ? "out" : ""}">
                ${outOfStock ? "Currently unavailable" : `In stock (${p.stock} left)`}
              </div>
              <button
                class="btn btn-primary"
                type="button"
                ${outOfStock ? "disabled" : ""}
                onclick="addToCart(${p.id})"
              >
                ${outOfStock ? "Out of Stock" : "Add to Cart"}
              </button>
            </div>
          </div>
        </article>
      `;
    })
    .join("");
}

function addToCart(productId) {
  const product = products.find((p) => p.id === productId);
  if (!product || product.stock <= 0) return;

  const existing = cart.find((item) => item.productId === productId);
  if (existing) {
    if (existing.quantity < product.stock) {
      existing.quantity += 1;
    }
  } else {
    cart.push({
      productId: product.id,
      name: product.name,
      price: Number(product.price),
      imageUrl: product.imageUrl,
      quantity: 1,
    });
  }

  saveCart();
  openCart();
}

function updateQty(productId, delta) {
  const item = cart.find((i) => i.productId === productId);
  if (!item) return;

  item.quantity += delta;
  if (item.quantity <= 0) {
    cart = cart.filter((i) => i.productId !== productId);
  }
  saveCart();
}

function renderCart() {
  const totalCount = cart.reduce((sum, item) => sum + item.quantity, 0);
  const totalCost = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);

  cartCount.textContent = totalCount;
  cartTotalEl.textContent = formatPrice(totalCost);

  if (cart.length === 0) {
    cartItemsEl.innerHTML = `<div class="empty-state">Your cart is empty. Add an item to start!</div>`;
    return;
  }

  cartItemsEl.innerHTML = cart
    .map(
      (item) => `
      <div class="cart-item">
        <img src="${escapeHtml(item.imageUrl)}" alt="${escapeHtml(item.name)}" />
        <div>
          <div style="font-weight:600;font-size:0.9rem;">${escapeHtml(item.name)}</div>
          <div style="color:var(--muted);font-size:0.82rem;">${formatPrice(item.price)} each</div>
          <div class="qty-controls">
            <button class="qty-btn" type="button" onclick="updateQty(${item.productId}, -1)">-</button>
            <span>${item.quantity}</span>
            <button class="qty-btn" type="button" onclick="updateQty(${item.productId}, 1)">+</button>
          </div>
        </div>
        <div style="font-weight:700;">${formatPrice(item.price * item.quantity)}</div>
      </div>
    `
    )
    .join("");
}

async function openDetail(productId) {
  let p = products.find((item) => item.id === productId);
  if (!p) {
    const res = await fetch(`${API_PRODUCTS}/${productId}`);
    if (!res.ok) return;
    p = await res.json();
  }

  modalBody.innerHTML = `
    <img class="modal-img" src="${escapeHtml(p.imageUrl)}" alt="${escapeHtml(p.name)}" />
    <div>
      <span class="eyebrow">${escapeHtml(p.collectionName)} • ${escapeHtml(p.category)}</span>
      <h2 style="margin:8px 0 10px;">${escapeHtml(p.name)}</h2>
      <p style="color:var(--muted);margin-bottom:14px;">${escapeHtml(p.description)}</p>
      <div style="font-size:1.5rem;font-weight:700;margin-bottom:6px;">${formatPrice(p.price)}</div>
      <div class="stock-note ${p.stock <= 0 ? "out" : ""}" style="margin-bottom:16px;">
        ${p.stock > 0 ? `In Stock (${p.stock} units in MySQL)` : "Currently out of stock"}
      </div>
      <button class="btn btn-primary" type="button" ${p.stock <= 0 ? "disabled" : ""}
        onclick="addToCart(${p.id}); closeModal();">
        Add to Cart
      </button>
    </div>
  `;
  productModal.classList.add("open");
  backdrop.classList.add("open");
}

function openCart() {
  checkoutAlert.innerHTML = "";
  cartDrawer.classList.add("open");
  backdrop.classList.add("open");
}

function closeCart() {
  cartDrawer.classList.remove("open");
  if (!productModal.classList.contains("open")) {
    backdrop.classList.remove("open");
  }
}

function closeModal() {
  productModal.classList.remove("open");
  if (!cartDrawer.classList.contains("open")) {
    backdrop.classList.remove("open");
  }
}

function selectCategory(cat) {
  activeCategory = cat;
  searchCategorySelect.value = cat;
  document.querySelectorAll(".pill").forEach((p) => {
    p.classList.toggle("active", p.dataset.category === cat);
  });
  currentPage = 0;
  fetchProducts();
}

checkoutForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  checkoutAlert.innerHTML = "";

  if (cart.length === 0) {
    checkoutAlert.innerHTML = `<div class="alert alert-error">Add at least one item before ordering.</div>`;
    return;
  }

  const payload = {
    customerName: document.getElementById("customerName").value,
    customerEmail: document.getElementById("customerEmail").value,
    shippingAddress: document.getElementById("shippingAddress").value,
    items: cart.map((item) => ({ productId: item.productId, quantity: item.quantity })),
  };

  const res = await fetch(API_ORDERS, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });

  const data = await res.json();
  if (!res.ok) {
    checkoutAlert.innerHTML = `<div class="alert alert-error">${escapeHtml(data.error || "Order failed.")}</div>`;
    return;
  }

  cart = [];
  saveCart();
  checkoutForm.reset();
  checkoutAlert.innerHTML = `
    <div class="alert alert-success">
      Order #${data.id} confirmed! Total: ${formatPrice(data.totalAmount)}.
      <a href="/orders.html" style="text-decoration:underline;font-weight:700;">View Orders</a>
    </div>
  `;
  fetchProducts();
});

categoryPills.addEventListener("click", (e) => {
  const btn = e.target.closest(".pill");
  if (!btn) return;
  selectCategory(btn.dataset.category);
});

searchCategorySelect.addEventListener("change", (e) => {
  selectCategory(e.target.value);
});

searchForm.addEventListener("submit", (e) => {
  e.preventDefault();
  searchQuery = searchInput.value;
  currentPage = 0;
  fetchProducts();
});

let searchTimer;
searchInput.addEventListener("input", (e) => {
  clearTimeout(searchTimer);
  searchTimer = setTimeout(() => {
    searchQuery = e.target.value;
    currentPage = 0;
    fetchProducts();
  }, 220);
});

pageSizeSelect.addEventListener("change", (e) => {
  pageSize = Number(e.target.value);
  currentPage = 0;
  fetchProducts();
});

prevPageBtn.addEventListener("click", () => {
  if (currentPage > 0) {
    currentPage--;
    fetchProducts();
    document.getElementById("catalog").scrollIntoView({ behavior: "smooth" });
  }
});

nextPageBtn.addEventListener("click", () => {
  if (currentPage + 1 < totalPages) {
    currentPage++;
    fetchProducts();
    document.getElementById("catalog").scrollIntoView({ behavior: "smooth" });
  }
});

document.getElementById("openCartBtn").addEventListener("click", openCart);
document.getElementById("closeCartBtn").addEventListener("click", closeCart);
document.getElementById("closeModalBtn").addEventListener("click", closeModal);
backdrop.addEventListener("click", () => {
  closeCart();
  closeModal();
});

renderCart();
fetchProducts();
