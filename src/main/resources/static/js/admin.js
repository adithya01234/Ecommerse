const API_PRODUCTS = "/api/products";
const API_PAGED = "/api/products/paged";

const productForm = document.getElementById("productForm");
const formHeading = document.getElementById("formHeading");
const adminAlert = document.getElementById("adminAlert");
const adminTableBody = document.getElementById("adminTableBody");
const adminCollectionFilter = document.getElementById("adminCollectionFilter");
const adminPageInfo = document.getElementById("adminPageInfo");
const adminPrevBtn = document.getElementById("adminPrevBtn");
const adminNextBtn = document.getElementById("adminNextBtn");

let catalog = [];
let adminPage = 0;
let adminTotalPages = 1;

function escapeHtml(text) {
  const div = document.createElement("div");
  div.textContent = text == null ? "" : String(text);
  return div.innerHTML;
}

async function loadCatalog() {
  const params = new URLSearchParams({ page: adminPage, size: 25 });
  const col = adminCollectionFilter.value;
  if (col && col !== "All") {
    params.set("collection", col);
  }

  const res = await fetch(`${API_PAGED}?${params}`);
  const pageData = await res.json();
  catalog = pageData.content || [];
  adminTotalPages = Math.max(pageData.totalPages || 1, 1);

  adminPageInfo.textContent = `Page ${adminPage + 1} of ${adminTotalPages} (${pageData.totalElements} items)`;
  adminPrevBtn.disabled = adminPage <= 0;
  adminNextBtn.disabled = adminPage + 1 >= adminTotalPages;

  adminTableBody.innerHTML = catalog
    .map(
      (p) => `
      <tr>
        <td>#${p.id}</td>
        <td><strong>${escapeHtml(p.name)}</strong></td>
        <td>${escapeHtml(p.collectionName)}</td>
        <td>${escapeHtml(p.category)}</td>
        <td>$${Number(p.price).toFixed(2)}</td>
        <td>${p.stock}</td>
        <td style="display:flex;gap:8px;">
          <button class="btn btn-outline" type="button" onclick="editProduct(${p.id})">Edit</button>
          <button class="btn btn-danger" type="button" onclick="deleteProduct(${p.id})">Delete</button>
        </td>
      </tr>
    `
    )
    .join("");
}

function editProduct(id) {
  const p = catalog.find((item) => item.id === id);
  if (!p) return;

  formHeading.textContent = `Edit Product #${p.id}`;
  document.getElementById("productId").value = p.id;
  document.getElementById("name").value = p.name;
  document.getElementById("category").value = p.category;
  document.getElementById("collectionName").value = p.collectionName;
  document.getElementById("price").value = p.price;
  document.getElementById("stock").value = p.stock;
  document.getElementById("imageUrl").value = p.imageUrl;
  document.getElementById("featured").checked = Boolean(p.featured);
  document.getElementById("description").value = p.description;
  window.scrollTo({ top: 0, behavior: "smooth" });
}

async function deleteProduct(id) {
  if (!confirm("Delete this product from MySQL?")) return;

  const res = await fetch(`${API_PRODUCTS}/${id}`, { method: "DELETE" });
  if (res.ok) {
    adminAlert.innerHTML = `<div class="alert alert-success">Product #${id} deleted.</div>`;
    loadCatalog();
  } else {
    adminAlert.innerHTML = `<div class="alert alert-error">Could not delete (product may exist in past orders).</div>`;
  }
}

function resetForm() {
  productForm.reset();
  document.getElementById("productId").value = "";
  document.getElementById("imageUrl").value = "/images/headphones.jpg";
  formHeading.textContent = "Add New Product";
}

productForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  adminAlert.innerHTML = "";

  const id = document.getElementById("productId").value;
  const payload = {
    name: document.getElementById("name").value.trim(),
    category: document.getElementById("category").value,
    collectionName: document.getElementById("collectionName").value,
    price: Number(document.getElementById("price").value),
    stock: Number(document.getElementById("stock").value),
    imageUrl: document.getElementById("imageUrl").value.trim(),
    featured: document.getElementById("featured").checked,
    description: document.getElementById("description").value.trim(),
  };

  const method = id ? "PUT" : "POST";
  const url = id ? `${API_PRODUCTS}/${id}` : API_PRODUCTS;

  const res = await fetch(url, {
    method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });

  if (res.ok) {
    adminAlert.innerHTML = `<div class="alert alert-success">Product saved to MySQL!</div>`;
    resetForm();
    loadCatalog();
  } else {
    const err = await res.json();
    adminAlert.innerHTML = `<div class="alert alert-error">${escapeHtml(err.error || "Save failed.")}</div>`;
  }
});

adminCollectionFilter.addEventListener("change", () => {
  adminPage = 0;
  loadCatalog();
});

adminPrevBtn.addEventListener("click", () => {
  if (adminPage > 0) {
    adminPage--;
    loadCatalog();
  }
});

adminNextBtn.addEventListener("click", () => {
  if (adminPage + 1 < adminTotalPages) {
    adminPage++;
    loadCatalog();
  }
});

document.getElementById("resetFormBtn").addEventListener("click", resetForm);

loadCatalog();
