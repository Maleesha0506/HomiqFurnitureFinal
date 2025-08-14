async function loadCartItems() {

    const popup = new Notification();
    const response = await fetch("LoadCartItems");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            const cart_item_container = document.getElementById("cart-item-container");
            cart_item_container.innerHTML = "";

            let total = 0;
            let totalQty = 0;

            json.cartItems.forEach(cart => {
                let productSubTotal = cart.product.price * cart.qty;
                total += productSubTotal;
                totalQty += cart.qty;
                let tableData = ` <tr id="cart-item-row-${cart.product.id}" data-product-id="${cart.product.id}">
                                        <td class="product-remove"><a href="#" class="remove-wishlist"><i class="fal fa-times"></i></a></td>
                                        <td class="product-thumbnail">
                                                        <a href="single-product.html?id=${cart.product.id}">
                                                                <img src="product-images\\${cart.product.id}\\image1.png" alt="Product">
                                                                            </a>
                                            </td>
                                        <td class="product-title"><a href="#">${cart.product.title}</a></td>
                                        <td class="product-price" data-title="Price">
                                                        <span class="currency-symbol">Rs. </span><span>${new Intl.NumberFormat("en-US",
                        {minimumFractionDigits: 2})
                        .format(cart.product.price)}
                                                          </span>
                                                        </td>
                                        <td class="product-quantity" data-title="Qty">
                                            <div class="pro-qty">
                                                <input type="number" class="quantity-input" value="${cart.qty}">
                                            </div>
                                        </td>
                                        <td class="product-subtotal" data-title="Subtotal"><span class="currency-symbol">Rs. </span>
                                                            <span>${new Intl.NumberFormat("en-US",
                        {minimumFractionDigits: 2})
                        .format(productSubTotal)}</span>
                                              </td>
                                    </tr>
                                 `;
                cart_item_container.innerHTML += tableData;

            });

            document.getElementById("order-total-quantity").innerHTML = totalQty;
            document.getElementById("order-total-amount").innerHTML = new Intl.NumberFormat("en-US",
                    {minimumFractionDigits: 2})
                    .format(total);

        } else {
            popup.error({
                message: json.message
            });
        }
        console.log(json);
    } else {
        popup.error({
            message: "Cart Items Loading Failed..."
        });
    }
}

function recalculateTotals() {
    let total = 0;
    let totalQty = 0;
    const rows = document.querySelectorAll("#cart-item-container tr");

    rows.forEach(row => {
        const priceString = row.querySelector(".product-price span:last-child").innerHTML.replace(/,/g, '');
        const qty = parseInt(row.querySelector(".quantity-input").value);
        const price = parseFloat(priceString);

        if (!isNaN(qty) && !isNaN(price)) {
            const subtotal = price * qty;
            row.querySelector(".product-subtotal span:last-child").innerHTML = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(subtotal);
            total += subtotal;
            totalQty += qty;
        }
    });

    document.getElementById("order-total-quantity").innerHTML = totalQty;
    document.getElementById("order-total-amount").innerHTML = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(total);
}

async function updateCart(productId, action) {
    const popup = new Notification();
    let url = "UpdateCartServlet?action=" + action;
    if (productId) {
        url += "&prId=" + productId;
    }

    const response = await fetch(url);
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            popup.success({ message: json.message });
            if (action === 'clear') {
                document.getElementById("cart-item-container").innerHTML = "";
            } else if (action === 'remove') {
                const rowToRemove = document.getElementById("cart-item-row-" + productId);
                if (rowToRemove) {
                    rowToRemove.remove();
                }
            }
            recalculateTotals();
        } else {
            popup.error({ message: json.message || "Update failed. Please try again." });
        }
    } else {
        popup.error({ message: "An error occurred while updating the cart." });
    }
}

document.addEventListener("DOMContentLoaded", function() {
    const cartContainer = document.getElementById("cart-item-container");
    if (cartContainer) {
        cartContainer.addEventListener('click', function(event) {
            const removeBtn = event.target.closest('.remove-wishlist');
            if (removeBtn) {
                event.preventDefault();
                const cartRow = event.target.closest('tr');
                const productId = cartRow.dataset.productId;
                if (productId) {
                    updateCart(productId, 'remove');
                }
            }
        });
    }

    const clearCartBtn = document.querySelector('.cart-clear');
    if (clearCartBtn) {
        clearCartBtn.addEventListener('click', function(event) {
            event.preventDefault();
            updateCart(null, 'clear');
        });
    }
});
