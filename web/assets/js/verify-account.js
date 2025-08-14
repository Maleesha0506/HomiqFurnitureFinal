async function verifyAccount(){
    
    const code = document.getElementById("code").value;
    
    const verify={
        code: code
    };
    
    const verifyJSON= JSON.stringify(verify);
    
    const response = await fetch(
            "VerifyAccount",
        {
            method: "POST",
            body: verifyJSON,
            header:{
                "Content-type":"application/json"
            }
        });
        
       if (response.ok) {
        const json = await response.json();
            if (json.status) {
            window.location = "index.html";
        } else {
            if (json.message === "1") {
                window.location = "sign-in.html";
            } else {
                document.getElementById("message").innerHTML = json.message;
            }
        }
    } else {
        document.getElementById("message").innerHTML = "Unable to verify your account.";
    }
}


