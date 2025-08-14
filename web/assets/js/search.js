async function loadData() {

    const popup = new Notification();
    const response = await fetch("LoadData");

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            loadOptions("category", json.categoryList, "name");
            loadOptions("material", json.materialList, "name");

            updateProductView(json);
            renderPagination(json.allProductCount, 0);
            console.log(json);
        } else {
            popup.error({
                message: "Somthing went wrong"
            });
        }
    } else {
        popup.error({
            message: "Somthing went wrong"
        });
    }
}

const PAGE_SIZE = 8;

function renderPagination(totalProducts, currentPage) {
    const paginationContainer = document.querySelector('.product_sorting_container_top .pages');
    if (!paginationContainer) return;

    paginationContainer.innerHTML = ''; // Clear existing static content
    const totalPages = Math.ceil(totalProducts / PAGE_SIZE);

    if (totalPages <= 1) {
        return; // No pagination needed
    }

    let paginationHTML = `
        <nav aria-label="Page navigation example">
          <ul class="pagination justify-content-center">
    `;

    // Previous Button
    const prevDisabled = (currentPage === 0) ? 'disabled' : '';
    const prevOnClick = (currentPage === 0) ? '' : `onclick="searchProduct(${ (currentPage - 1) * PAGE_SIZE })"`;
    paginationHTML += `
        <li class="page-item ${prevDisabled}">
          <a class="page-link" href="#" aria-label="Previous" ${prevOnClick}>
            <span aria-hidden="true">&laquo;</span>
            <span class="sr-only">Previous</span>
          </a>
        </li>
    `;

    // Page Numbers
    for (let i = 0; i < totalPages; i++) {
        const firstResult = i * PAGE_SIZE;
        const pageNum = i + 1;
        const activeClass = (i === currentPage) ? 'active' : '';
        paginationHTML += `
            <li class="page-item ${activeClass}">
                <a class="page-link" href="#" onclick="event.preventDefault(); searchProduct(${firstResult});">${pageNum}</a>
            </li>
        `;
    }

    // Next Button
    const nextDisabled = (currentPage === totalPages - 1) ? 'disabled' : '';
    const nextOnClick = (currentPage === totalPages - 1) ? '' : `onclick="searchProduct(${ (currentPage + 1) * PAGE_SIZE })"`;
    paginationHTML += `
        <li class="page-item ${nextDisabled}">
          <a class="page-link" href="#" aria-label="Next" ${nextOnClick}>
            <span aria-hidden="true">&raquo;</span>
            <span class="sr-only">Next</span>
          </a>
        </li>
    `;

    paginationHTML += `
          </ul>
        </nav>
    `;

    paginationContainer.innerHTML = paginationHTML;
}


function loadOptions(prefix, dataList, property) {
    let options = document.getElementById(prefix + "-options");

    options.innerHTML = "";

    dataList.forEach(item => {
        let li = document.createElement("li");
        li.innerHTML = `
            <i class="fa fa-square-o" aria-hidden="true"></i>
            <span>${item[property]}</span>
        `;
        options.appendChild(li);
    });

    const all_li = options.querySelectorAll("li");
    all_li.forEach(list => {
        list.addEventListener("click", function () {
            let icon = this.querySelector("i");
            let isCurrentlyChecked = icon.classList.contains("fa-check-square-o");

            all_li.forEach(y => {
                let yIcon = y.querySelector("i");
                if (yIcon) {
                    yIcon.classList.remove("fa-check-square-o");
                    yIcon.classList.add("fa-square-o");
                }
                y.classList.remove("chosen");
            });

            if (!isCurrentlyChecked) {
                icon.classList.remove("fa-square-o");
                icon.classList.add("fa-check-square-o");
                this.classList.add("chosen");
            }
        });
    });
}


async function searchProduct(firstResult) {

//    const popup = new Notification();

    const category_name = document.getElementById("category-options")
            .querySelector(".chosen")?.querySelector("span").innerHTML;

    const material_name = document.getElementById("material-options")
            .querySelector(".chosen")?.querySelector("span").innerHTML;

    const price_range_start = $("#slider-range").slider("values", 0);
    const price_range_end = $("#slider-range").slider("values", 1);
    
    const sort_value = document.getElementById("st-sort").textContent;

    const data = {
        firstResult: firstResult,
        categoryName: category_name,
        materialName: material_name,
        priceStart: price_range_start,
        priceEnd: price_range_end,
        sortValue: sort_value
    };

    const dataJSON = JSON.stringify(data);

    const response = await fetch("SearchProducts",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: dataJSON
            });


    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            console.log(json);
            updateProductView(json);
            const currentPage = firstResult / PAGE_SIZE;
            renderPagination(json.allProductCount, currentPage);
            popup.success({
                message: "Product Loading Complete..."
            });
        } else {
            popup.error({
                message: "Somthing went wrong. Please try again later"
            });
        }
    } else {
        popup.error({
            message: "Somthing went wrong. Please try again later"
        });
    }
}


const st_product = document.querySelector(".product-template");
let st_pagination_button = document.getElementById("st-pagination-button");
let current_page = 0;

function updateProductView(json) {

    const product_container = document.getElementById("st-product-container");
    product_container.innerHTML = "";
    json.productList.forEach(product => {
        let st_product_clone = st_product.cloneNode(true);
        st_product_clone.classList.remove("product-template");
        st_product_clone.style.display = "block";

        const productLink = "single-product.html?id=" + product.id;

        const imageDiv = st_product_clone.querySelector(".product_image");
        const image = imageDiv.querySelector("img");
        image.src = "product-images/" + product.id + "/image1.png";

        const link = document.createElement('a');
        link.href = productLink;
        link.appendChild(image);

        imageDiv.innerHTML = '';
        imageDiv.appendChild(link);

        st_product_clone.querySelector(".add_to_cart_button").addEventListener(
                "click", (e) => {
            addToCart(product.id, 1);
            e.preventDefault();
        });
        st_product_clone.querySelector(".product_name a").href = "single-product.html?id=" + product.id;
        st_product_clone.querySelector(".product_name a").innerHTML = product.title;
        st_product_clone.querySelector(".price span").innerHTML = new Intl.NumberFormat(
                "en-US",
                {minimumFractionDigits: 2})
                .format(product.price);
        ;
        product_container.appendChild(st_product_clone);
    });

    if ($('.product-grid').data('isotope')) {
        $('.product-grid').isotope('destroy');
    }

    $('.product-grid').isotope({
        itemSelector: '.product-item',
        layoutMode: 'fitRows',
        getSortData: {
            price: function (itemElement) {
                var priceText = $(itemElement).find('.price span').text().replace(/,/g, '');
                return parseFloat(priceText);
            },
            name: '.product_name'
        }
    });
}

document.addEventListener('DOMContentLoaded', () => {
    const searchInput = document.getElementById('headerSearchInput');
    const searchResultsContainer = document.getElementById('headerSearchResults');
    let debounceTimer;

    searchInput.addEventListener('keyup', () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(() => {
            const searchTerm = searchInput.value.trim();
            if (searchTerm.length > 0) {
                performRealTimeSearch(searchTerm);
            } else {
                searchResultsContainer.classList.remove('show');
            }
        }, 300);
    });

    async function performRealTimeSearch(searchTerm) {
        const data = {
            searchValue: searchTerm,
            firstResult: 0
        };

        try {
            const response = await fetch('SearchProducts', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            });

            if (response.ok) {
                const json = await response.json();
                if (json.status) {
                    renderSearchResults(json.productList);
                } else {
                    displayNoResults();
                }
            }
        } catch (error) {
            console.error('Search error:', error);
        }
    }

    function renderSearchResults(products) {
        searchResultsContainer.innerHTML = '';
        if (products.length > 0) {
            products.forEach(product => {
                const item = document.createElement('div');
                item.classList.add('header-result-item');
                item.innerHTML = `
                    <div class="header-result-icon">${product.title.charAt(0)}</div>
                    <div class="header-result-content">
                        <div class="header-result-title">${product.title}</div>
                        <div class="header-result-category">In Stock</div>
                    </div>
                `;
                item.addEventListener('click', () => {
                    window.location.href = `single-product.html?id=${product.id}`;
                });
                searchResultsContainer.appendChild(item);
            });
        } else {
            displayNoResults();
        }
        searchResultsContainer.classList.add('show');
    }

    function displayNoResults() {
        searchResultsContainer.innerHTML = '<div class="header-no-results">No products found.</div>';
        searchResultsContainer.classList.add('show');
    }

    document.addEventListener('click', (e) => {
        if (!searchResultsContainer.contains(e.target) && !searchInput.contains(e.target)) {
            searchResultsContainer.classList.remove('show');
        }
    });
});

async function addToCart(productId, qty) {
    const popup = new Notification();
    const response = await fetch("AddToCart?prId=" + productId + "&qty=" + qty);
    if (response.ok) {
        const json = await response.json();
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

