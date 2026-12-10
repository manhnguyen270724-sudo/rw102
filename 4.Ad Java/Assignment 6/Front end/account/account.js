var API_BASE_URL = "http://localhost:8082/api/v1";
var idUpdate = -1;

loadDepartments();
loadPositions();
loadTable();

function loadSelectOptions(endpoint, selectId, placeholderText, errorMessage) {
    $.ajax({
        type: "GET",
        url: API_BASE_URL + endpoint,
        dataType: "JSON",
        success: function (response) {
            var $select = $(selectId);
            $select.empty();
            $select.append(`<option value="">${escapeHtml(placeholderText)}</option>`);

            for (var i = 0; i < response.length; i++) {
                $select.append(
                    `<option value="${response[i].id}">${escapeHtml(response[i].name)}</option>`,
                );
            }
        },
        error: function (error) {
            console.log(error);
            showPageAlert(errorMessage, "danger");
        },
    });
}

function loadDepartments() {
    loadSelectOptions(
        "/departments",
        "#inputDepartmentId",
        "-- Select department --",
        "Không thể tải danh sách department!",
    );
}

function loadPositions() {
    loadSelectOptions(
        "/positions",
        "#inputPositionId",
        "-- Select position --",
        "Không thể tải danh sách position!",
    );
}

function loadTable() {
    var keyword = $("#inputSearch").val().trim();
    var requestUrl =
        keyword !== ""
            ? API_BASE_URL + "/accounts/search?userName=" + encodeURIComponent(keyword)
            : API_BASE_URL + "/accounts";

    $.ajax({
        type: "GET",
        url: requestUrl,
        dataType: "JSON",
        success: function (response) {
            renderAccountTable(response);
        },
        error: function (error) {
            console.log(error);
            showPageAlert(
                getErrorMessage(error, "Không thể tải danh sách account!"),
                "danger",
            );
        },
    });
}

function renderAccountTable(accounts) {
    var $tbody = $(".account-table-body");
    $tbody.empty();

    if (!accounts || accounts.length === 0) {
        $tbody.append(
            '<tr><td colspan="8" class="text-center">No account found!</td></tr>',
        );
        return;
    }

    for (var i = 0; i < accounts.length; i++) {
        var account = accounts[i];
        var createDate = account.createDate
            ? account.createDate.replace("T", " ")
            : "";

        $tbody.append(`
            <tr>
                <td>${account.id}</td>
                <td>${escapeHtml(account.email)}</td>
                <td>${escapeHtml(account.userName)}</td>
                <td>${escapeHtml(account.fullName || "NO NAME")}</td>
                <td>${escapeHtml(account.departmentName || "")}</td>
                <td>${escapeHtml(account.positionName || "")}</td>
                <td>${escapeHtml(createDate)}</td>
                <td>
                    <button type="button" class="btn btn-warning btn-sm" onclick="editAccount(${account.id})">
                        <span class="glyphicon glyphicon-pencil" aria-hidden="true"></span>
                    </button>
                    <button type="button" class="btn btn-danger btn-sm" onclick="deleteAccount(${account.id})">
                        <span class="glyphicon glyphicon-trash" aria-hidden="true"></span>
                    </button>
                </td>
            </tr>`);
    }
}

function clearSearch() {
    $("#inputSearch").val("");
    loadTable();
}

function openCreateModal() {
    resetModal();
    $(".modal-title").text("Create account");
    $("#modal-id").modal("show");
}

function editAccount(id) {
    resetModal();
    idUpdate = id;
    $(".modal-title").text("Update account");

    $.ajax({
        type: "GET",
        url: API_BASE_URL + "/accounts/" + id,
        dataType: "JSON",
        success: function (response) {
            $("#inputEmail").val(response.email || "");
            $("#inputUserName").val(response.userName || "");
            $("#inputFullName").val(response.fullName || "");
            $("#inputDepartmentId").val(response.departmentId || "");
            $("#inputPositionId").val(response.positionId || "");
            $("#modal-id").modal("show");
        },
        error: function (error) {
            console.log(error);
            showPageAlert(
                getErrorMessage(error, "Account not found!"),
                "danger",
            );
            loadTable();
        },
    });
}

function deleteAccount(id) {
    var confirmed = window.confirm(
        "Bạn có chắc chắn muốn xóa account này không?",
    );
    if (!confirmed) {
        return;
    }

    $.ajax({
        type: "DELETE",
        url: API_BASE_URL + "/accounts/" + id,
        success: function () {
            loadTable();
            showPageAlert("Delete account successfully!", "success");
        },
        error: function (error) {
            console.log(error);
            showPageAlert(
                getErrorMessage(error, "Account not found!"),
                "danger",
            );
            loadTable();
        },
    });
}

function buildAccountFormPayload() {
    var email = $("#inputEmail").val().trim();
    var userName = $("#inputUserName").val().trim();
    var fullName = $("#inputFullName").val().trim();
    var departmentId = $("#inputDepartmentId").val();
    var positionId = $("#inputPositionId").val();

    if (email === "") {
        return { error: "Email không được để trống!" };
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        return { error: "Email không đúng định dạng!" };
    }
    if (userName === "") {
        return { error: "User name không được để trống!" };
    }
    if (departmentId === "") {
        return { error: "Vui lòng chọn department!" };
    }
    if (positionId === "") {
        return { error: "Vui lòng chọn position!" };
    }

    return {
        data: {
            email: email,
            userName: userName,
            fullName: fullName,
            departmentId: Number(departmentId),
            positionId: Number(positionId),
        },
    };
}

function submitAccountForm(method, url, payload, successMessage) {
    $.ajax({
        type: method,
        url: url,
        data: JSON.stringify(payload),
        contentType: "application/json",
        success: function () {
            resetModal();
            $("#modal-id").modal("hide");
            loadTable();
            showPageAlert(successMessage, "success");
        },
        error: function (error) {
            console.log(error);
            showFormError(getErrorMessage(error, "Account operation failed!"));
        },
    });
}

function save() {
    hideFormError();
    var result = buildAccountFormPayload();
    if (result.error) {
        showFormError(result.error);
        return;
    }

    if (idUpdate === -1) {
        submitAccountForm(
            "POST",
            API_BASE_URL + "/accounts",
            result.data,
            "Create account successfully!",
        );
    } else {
        submitAccountForm(
            "PUT",
            API_BASE_URL + "/accounts/" + idUpdate,
            result.data,
            "Update account successfully!",
        );
    }
}

$("#accountForm").on("submit", function (event) {
    event.preventDefault();
    save();
});

$("#modal-id").on("hidden.bs.modal", function () {
    resetModal();
});

function resetModal() {
    $("#inputEmail").val("");
    $("#inputUserName").val("");
    $("#inputFullName").val("");
    $("#inputDepartmentId").val("");
    $("#inputPositionId").val("");
    hideFormError();
    idUpdate = -1;
}

function showFormError(message) {
    $("#formErrorAlert").text(message).show();
}

function hideFormError() {
    $("#formErrorAlert").hide().text("");
}

function showPageAlert(message, type) {
    var $alert = $("#pageAlert");
    $alert
        .removeClass("alert-success alert-danger alert-warning alert-info")
        .addClass("alert-" + type)
        .text(message)
        .show();
}

function getErrorMessage(error, fallbackMessage) {
    if (error.responseJSON && error.responseJSON.message) {
        return error.responseJSON.message;
    }
    if (error.responseText) {
        return error.responseText;
    }
    return fallbackMessage || "Account operation failed!";
}

function escapeHtml(value) {
    if (value === null || value === undefined) {
        return "";
    }

    return String(value)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}
