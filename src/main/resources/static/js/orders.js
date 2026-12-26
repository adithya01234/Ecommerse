const API_ORDERS = "/api/orders";
const ordersList = document.getElementById("ordersList");
const orderSearchForm = document.getElementById("orderSearchForm");
const emailSearch = document.getElementById("emailSearch");

function escapeHtml(text) {
  const div = document.createElement("div");
  div.textContent = text == null ? "" : String(text);
  return div.innerHTML;
}

function formatPrice(amount) {
  return "$" + Number(amount).toFixed(2);
}

async function loadOrders(email = "") {
  const url = email ? `${API_ORDERS}?email=${encodeURIComponent(email)}` : API_ORDERS;
  const res = await fetch(url);
  if (!res.ok) {
    ordersList.innerHTML = `<div class="panel empty-state">Could not fetch orders.</div>`;
    return;
  }

  const orders = await res.json();
  if (orders.length === 0) {
    ordersList.innerHTML = `<div class="panel empty-state">No orders found yet. Place one from the Shop page!</div>`;
    return;
  }

  ordersList.innerHTML = orders
    .map(
      (order) => `
      <div class="panel">
        <div style="display:flex;justify-content:space-between;flex-wrap:wrap;gap:10px;margin-bottom:12px;">
          <div>
            <strong>Order #${order.id}</strong>
            <div style="color:var(--muted);font-size:0.86rem;">
              ${escapeHtml(order.customerName)} (${escapeHtml(order.customerEmail)})
            </div>
            <div style="color:var(--muted);font-size:0.84rem;">
              Ship to: ${escapeHtml(order.shippingAddress)}
            </div>
          </div>
          <div style="text-align:right;">
            <span class="status-pill">${escapeHtml(order.status)}</span>
            <div style="font-weight:700;font-size:1.1rem;margin-top:6px;">
              ${formatPrice(order.totalAmount)}
            </div>
          </div>
        </div>
        <table>
          <thead>
            <tr>
              <th>Item</th>
              <th>Unit Price</th>
              <th>Qty</th>
              <th>Subtotal</th>
            </tr>
          </thead>
          <tbody>
            ${order.items
              .map(
                (item) => `
                <tr>
                  <td>${escapeHtml(item.productName)}</td>
                  <td>${formatPrice(item.unitPrice)}</td>
                  <td>${item.quantity}</td>
                  <td>${formatPrice(Number(item.unitPrice) * item.quantity)}</td>
                </tr>
              `
              )
              .join("")}
          </tbody>
        </table>
      </div>
    `
    )
    .join("");
}

orderSearchForm.addEventListener("submit", (e) => {
  e.preventDefault();
  loadOrders(emailSearch.value.trim());
});

document.getElementById("showAllBtn").addEventListener("click", () => {
  emailSearch.value = "";
  loadOrders();
});

loadOrders();
