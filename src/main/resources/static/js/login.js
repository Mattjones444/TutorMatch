const loginModal = document.getElementById("login-modal");

if (loginModal && typeof loginModal.showModal === "function") {

    loginModal.close();
    loginModal.showModal();

    loginModal.addEventListener("cancel", function (event) {

        event.preventDefault();
        window.location.href = "/";

    });

}