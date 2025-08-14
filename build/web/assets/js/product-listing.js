let subcategoryList;

async function loadProductData() {
    
    const response = await fetch("LoadProdcutData");
    
    if (response.ok) {
        const json = await response.json();
        
        if (json.status) {
            loadSelect("category", json.categoryList, "name");
            
            subcategoryList = json.subcategoryList;

            loadSelect("size", json.sizeList, "type");
            loadSelect("material", json.materialList, "name");
        } else {
            document.getElementById("message").innerHTML = "Something went wrong. Please try again later";
        }
    } else {
        document.getElementById("message").innerHTML = "Product loading failed. Please try again";
    }
}


function loadSelect(selectId, items, property) {
    const select = document.getElementById(selectId);
    items.forEach(item => {
        const option = document.createElement("option");
        option.value = item.id;
        option.innerHTML = item[property];
        select.appendChild(option);
    });
}


function loadSubCategory() {
    const categoryId = document.getElementById("category").value;
    const subcategorySelect = document.getElementById("subcategory");
    subcategorySelect.length = 1;
    subcategoryList.forEach(item => {
        if (item.category.id === parseInt(categoryId)) {
            const option = document.createElement("option");
            option.value = item.id;
            option.innerHTML = item.name;
            subcategorySelect.appendChild(option);
        }
    });
}


async function saveProduct() {
    const popup = new Notification();
    const categoryId = document.getElementById("category").value;
    const subcategoryId = document.getElementById("subcategory").value;
    const title = document.getElementById("title").value;
    const description = document.getElementById("description").value;
    const sizeId = document.getElementById("size").value;
    const materialId = document.getElementById("material").value;
    const price = document.getElementById("price").value;
    const qty = document.getElementById("qty").value;

    const image1 = document.getElementById("img1").files[0];
    const image2 = document.getElementById("img2").files[0];
    const image3 = document.getElementById("img3").files[0];

    const form = new FormData();
    
    form.append("categoryId", categoryId);
    form.append("subcategoryId", subcategoryId);
    form.append("title", title);
    form.append("description", description);
    form.append("sizeId", sizeId);
    form.append("materialId", materialId);
    form.append("price", price);
    form.append("qty", qty);
    form.append("image1", image1);
    form.append("image2", image2);
    form.append("image3", image3);

    const response = await fetch("SaveProduct", {
        method: "POST",
        body: form
    });
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            popup.success({
                message: "New product added successfully"
            });
            document.getElementById("category").value = 0;
            document.getElementById("subcategory").value = 0;
            document.getElementById("title").value="";
            document.getElementById("description").value = "";
            document.getElementById("size").value = 0;
            document.getElementById("material").value = 0;
            document.getElementById("price").value="0.00";
            document.getElementById("qty").value = 1;
            document.getElementById("img1").value = "";
            document.getElementById("img2").value = "";
            document.getElementById("img3").value = "";
        } else {
            if (json.message === "Please login") {
                window.location = "sign-in.html";
            } else {
                popup.error({
                    message: json.message
                });
            }
        }
    } else {

    }
}