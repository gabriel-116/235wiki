// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
// Client-side validation used together with the HTML5 attributes
// (required, minlength, maxlength). Returning false stops the form from being submitted,
// which avoids sending invalid requests to the server.

// Login form: make sure both fields contain something before submitting
function validateLoginForm() {
    var username = document.getElementById("username");
    var password = document.getElementById("password");

    if (username.value.trim() === "") {
        alert("Please enter your username.");
        username.focus();
        return false;
    }
    if (password.value === "") {
        alert("Please enter your password.");
        password.focus();
        return false;
    }
    return true;
}

// Registration form: check the trimmed username, password length and matching passwords
function validateRegisterForm() {
    var username = document.getElementById("username");
    var password = document.getElementById("password");
    var confirmPassword = document.getElementById("confirmPassword");

    var cleanUsername = username.value.trim();
    if (cleanUsername.length < 3) {
        alert("Username must be at least 3 characters long.");
        username.focus();
        return false;
    }
    if (password.value.length < 4) {
        alert("Password must be at least 4 characters long.");
        password.focus();
        return false;
    }
    if (password.value !== confirmPassword.value) {
        alert("The two passwords do not match.");
        confirmPassword.focus();
        return false;
    }
    return true;
}

// Article form: extra checks with trimmed values and a save confirmation
function validateArticleForm() {
    var title = document.getElementById("title");
    var content = document.getElementById("content");
    var category = document.getElementById("categoryId");

    var cleanTitle = title.value.trim();
    var cleanContent = content.value.trim();

    if (cleanTitle.length < 3) {
        alert("Title must be at least 3 characters long.");
        title.focus();
        return false;
    }
    if (cleanContent.length < 10) {
        alert("Content must be at least 10 characters long.");
        content.focus();
        return false;
    }
    if (category.value === "") {
        alert("Please select a category.");
        category.focus();
        return false;
    }

    // Ask the admin to confirm before saving the changes
    return confirm("Are you sure you want to save this article?");
}

// Category form: check the name and ask for confirmation before saving
function validateCategoryForm() {
    var nameInput = document.getElementById("name");
    var cleanName = nameInput.value.trim();

    if (cleanName.length < 2) {
        alert("Category name must be at least 2 characters long.");
        nameInput.focus();
        return false;
    }
    return confirm("Create the category \"" + cleanName + "\"?");
}

// Delete confirmation page: final confirmation before deleting an article
function confirmArticleDelete() {
    return confirm("Are you sure you want to delete this article? This cannot be undone.");
}
