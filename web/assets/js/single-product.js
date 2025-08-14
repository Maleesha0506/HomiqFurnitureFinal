async function loadData() {

    const searchParams = new URLSearchParams(window.location.search);

    if (searchParams.has("id")) {

        const productId = searchParams.get("id");
        console.log(productId);
        const response = await fetch("LoadSingleProduct?id=" + productId);

        if (response.ok) {
            const json = await response.json();
            const imagePath = `product-images/${json.product.id}/image1.png`;
            if (json.status) {
                console.log(json);

                document.getElementById("image1").style.backgroundImage = `url('${imagePath}')`;
                
                document.getElementById("thumb-image1").dataset.image = "product-images\\" + json.product.id + "\\image1.png";
                document.getElementById("thumb-image2").dataset.image = "product-images\\" + json.product.id + "\\image2.png";
                document.getElementById("thumb-image3").dataset.image = "product-images\\" + json.product.id + "\\image3.png";


                document.getElementById("thumb-image1").src = "product-images\\" + json.product.id + "\\image1.png";
                document.getElementById("thumb-image2").src = "product-images\\" + json.product.id + "\\image2.png";
                document.getElementById("thumb-image3").src = "product-images\\" + json.product.id + "\\image3.png";

                document.getElementById("product-title").innerHTML = json.product.title;
                document.getElementById("published-on").innerHTML = json.product.created_at;
                document.getElementById("product-price").innerHTML = new Intl.NumberFormat(
                        "en-US",
                        {minimumFractionDigits: 2})
                        .format(json.product.price);
                document.getElementById("category-name").innerHTML = json.product.category.name;
                document.getElementById("subcategory-name").innerHTML = json.product.subcategory.name;
                document.getElementById("size-type").innerHTML = json.product.size.type;
                document.getElementById("product-material").innerHTML = json.product.material.name;
                document.getElementById("product-stock").innerHTML = json.product.qty;

                document.getElementById("description").innerHTML = json.product.description;

                const addToCartMain = document.getElementById("add-to-cart-main");
                addToCartMain.addEventListener(
                        "click", (e) => {
                    addToCart(json.product.id, document.getElementById("quantity_value").innerHTML);
                    e.preventDefault();
                });

                const relatedProductsContainer = document.getElementById("related-products-container");

                for (const product of json.productList) {
                    const productHtml = `
                        <div class="col-12 col-md-4 col-lg-3 mb-5 mb-md-0">
                            <a class="product-item" href="single-product.html?id=${product.id}">
                                <img src="product-images/${product.id}/image1.png" class="img-fluid product-thumbnail">
                                <h3 class="product-title">${product.title}</h3>
                                <strong class="product-price">Rs. ${new Intl.NumberFormat('en-US', {minimumFractionDigits: 2}).format(product.price)}</strong>
                                <span class="icon-cross">
                                    <img src="assets/images/cross.svg" class="img-fluid">
                                </span>
                            </a>
                        </div>
                    `;
                    relatedProductsContainer.innerHTML += productHtml;
                }

            } else {
                window.location = "index.html";
            }
        } else {
            window.location = "index.html";
        }
    }
}


async function addToCart(productId, qty) {
    const popup = new Notification();// link notification js in single-product.html
    const response = await fetch("AddToCart?prId=" + productId + "&qty=" + qty);
    if (response.ok) {
        const json = await response.json(); // await response.text();
        if (json.status) {
            popup.success({
                message: json.message
            });
        } else {
            popup.error({
                message: "Something went wrong. Try again"
            });

        }
    } else {
        popup.error({
            message: "Something went wrong. Try again"
        });
    }
}
