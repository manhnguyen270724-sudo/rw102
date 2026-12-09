var API_BASE_URL = "http://localhost:8082/api/v1";
var idUpdate = -1;

loadDepartments();
loadPositions();
loadTable();

function loadDepartments() {
    $.ajax({
        type: "GET",
        url: API_BASE_URL + "/departments",
        dataType: "JSON",
        success: function (response) {
            $("#inputDepartmentId").empty();
            $("#inputDepartmentId").append(
                '<option value="">-- Select department --</option>',
            );

            for (var i = 0; i < response.length; i++) {
                $("#inputDepartmentId").append(
                    `<option value="${response[i].id}">${escapeHtml(response[i].name)}</option>`,
                );
            }
        },
        error: function (error) {
            console.log(error);
            alert("Không thể tải danh sách department!");
        },
    });
}

function loadPositions() {
    $.ajax({
        type: "GET",
        url: API_BASE_URL + "/positions",
        dataType: "JSON",
        success: function (response) {
            $("#inputPositionId").empty();
            $("#inputPositionId").append(
                '<option value="">-- Select position --</option>',
            );

            for (var i = 0; i < response.length; i++) {
                $("#inputPositionId").append(
                    `<option value="${response[i].id}">${escapeHtml(response[i].name)}</option>`,
                );
            }
        },
        error: function (error) {
            console.log(error);
            alert("Không thể tải danh sách position!");
        },
    });
}

function loadTable() {
    var keyword = $("#inputSearch").val().trim().toLowerCase();

    $.ajax({
        type: "GET",
        url: API_BASE_URL + "/accounts",
        dataType: "JSON",
        success: function (response) {
            var filteredAccounts = response;

            if (keyword !== "") {
                filteredAccounts = response.filter(function (item) {
                    return (item.userName || "")
                        .toLowerCase()
                        .indexOf(keyword) !== -1;
                });
            }

            $(".account-table-body").empty();

            if (filteredAccounts.length === 0) {
                $(".account-table-body").append(
                    '<tr><td colspan="8" class="text-center">No account found!</td></tr>',
                );
                return;
            }

            for (var i = 0; i < filteredAccounts.length; i++) {
                var account = filteredAccounts[i];
                var departmentName = account.department
                    ? account.department.name
                    : "";
                var positionName = account.position
                    ? account.position.name
                    : "";
                var createDate = account.createDate
                    ? account.createDate.replace("T", " ")
                    : "";

                $(".account-table-body").append(`
                    <tr>
                        <td>${account.id}</td>
                        <td>${escapeHtml(account.email)}</td>
                        <td>${escapeHtml(account.userName)}</td>
                        <td>${escapeHtml(account.fullName || "NO NAME")}</td>
                        <td>${escapeHtml(departmentName)}</td>
                        <td>${escapeHtml(positionName)}</td>
                        <td>${escapeHtml(createDate)}</td>
                        <td>
                            <a class="btn btn-warning" data-toggle="modal" href="#modal-id" onclick="editAccount(${account.id})">
                                <span class="glyphicon glyphicon-pencil" aria-hidden="true"></span>
                            </a>
                            <button type="button" class="btn btn-danger" onclick="deleteAccount(${account.id})">
                                <span class="glyphicon glyphicon-trash" aria-hidden="true"></span>
                            </button>
                        </td>
                    </tr>`);
            }
        },
        error: function (error) {
            console.log(error);
            alert("Không thể tải danh sách account!");
        },
    });
}

$("#inputSearch").on("keypress", function (event) {
    if (event.which === 13) {
        event.preventDefault();
        loadTable();
    }
});

function deleteAccount(id) {
    var confirmed = window.confirm("Bạn có chắc chắn muốn xóa account này không?");

    if (confirmed) {
        $.ajax({
            type: "DELETE",
            url: API_BASE_URL + "/accounts/" + id,
            success: function () {
                loadTable();
                alert("Delete account successfully!");
            },
            error: function (error) {
                console.log(error);
                alert("Account not found!");
                loadTable();
            },
        });
    }
}

function create() {
    var departmentId = $("#inputDepartmentId").val();
    var positionId = $("#inputPositionId").val();

    if (departmentId === "") {
        alert("Vui lòng chọn department!");
        return;
    }

    if (positionId === "") {
        alert("Vui lòng chọn position!");
        return;
    }

    var newAccount = {
        email: $("#inputEmail").val().trim(),
        userName: $("#inputUserName").val().trim(),
        fullName: $("#inputFullName").val().trim(),
        departmentId: Number(departmentId),
        positionId: Number(positionId),
    };

    $.ajax({
        type: "POST",
        url: API_BASE_URL + "/accounts",
        data: JSON.stringify(newAccount),
        contentType: "application/json",
        success: function () {
            resetModal();
            $("#modal-id").modal("hide");
            loadTable();
            alert("Create account successfully!");
        },
        error: function (error) {
            console.log(error);
            var message = getErrorMessage(error);
            alert(message);
        },
    });
}

function editAccount(id) {
    idUpdate = id;

    $.ajax({
        type: "GET",
        url: API_BASE_URL + "/accounts/" + id,
        dataType: "JSON",
        success: function (response) {
            $("#inputEmail").val(response.email);
            $("#inputUserName").val(response.userName);
            $("#inputFullName").val(response.fullName || "");
            $("#inputDepartmentId").val(
                response.department ? response.department.id : "",
            );
            $("#inputPositionId").val(
                response.position ? response.position.id : "",
            );
        },
        error: function (error) {
            console.log(error);
            alert("Account not found!");
            $("#modal-id").modal("hide");
            loadTable();
        },
    });
}

function update() {
    var departmentId = $("#inputDepartmentId").val();
    var positionId = $("#inputPositionId").val();

    if (departmentId === "") {
        alert("Vui lòng chọn department!");
        return;
    }

    if (positionId === "") {
        alert("Vui lòng chọn position!");
        return;
    }

    var updateAccount = {
        email: $("#inputEmail").val().trim(),
        userName: $("#inputUserName").val().trim(),
        fullName: $("#inputFullName").val().trim(),
        departmentId: Number(departmentId),
        positionId: Number(positionId),
    };

    $.ajax({
        type: "PUT",
        url: API_BASE_URL + "/accounts/" + idUpdate,
        data: JSON.stringify(updateAccount),
        contentType: "application/json",
        success: function () {
            resetModal();
            $("#modal-id").modal("hide");
            loadTable();
            alert("Update account successfully!");
        },
        error: function (error) {
            console.log(error);
            var message = getErrorMessage(error);
            alert(message);
        },
    });
}

function resetModal() {
    $("#inputEmail").val("");
    $("#inputUserName").val("");
    $("#inputFullName").val("");
    $("#inputDepartmentId").val("");
    $("#inputPositionId").val("");
    idUpdate = -1;
}

$("#modal-id").on("hidden.bs.modal", function () {
    resetModal();
});

$("#modal-id").on("show.bs.modal", function () {
    $(".modal-title").empty();
    $(".modal-title").append(
        idUpdate === -1 ? "Create account" : "Update account",
    );
});

function save() {
    if (idUpdate === -1) {
        create();
    } else {
        update();
    }
}

function getErrorMessage(error) {
    if (error.responseJSON && error.responseJSON.message) {
        return error.responseJSON.message;
    }
    if (error.responseText) {
        return error.responseText;
    }
    return "Account operation failed!";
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
