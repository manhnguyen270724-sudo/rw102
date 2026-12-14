var idUpdate = -1; // id cần update

// hiển thị danh sách department
loadTable();

// hiển thị danh sách department
function loadTable() {
    // lấy giá trị ô search
    var keyword = $("#inputSearch").val().trim().toLowerCase();

    // call API để lấy danh sách department
    $.ajax({
        type: "GET", // TODO: method (GET)
        url: "http://localhost:8082/api/v1/departments", // TODO: url API danh sách department
        dataType: "JSON", // TODO: dataType (JSON)
        success: function (response) {
            //response: dữ liệu trả ra(kết quả)
            var filteredDepartments = response;

            // lọc theo keyword (name chứa keyword)
            if (keyword !== "") {
                filteredDepartments = response.filter(function (item) {
                    return item.name.toLowerCase().indexOf(keyword) !== -1;
                });
            }

            $(".department-table-body").empty(); // xóa hết nội dung trong tbody

            if (filteredDepartments.length === 0) {
                $(".department-table-body").append(
                    '<tr><td colspan="3" class="text-center">No department found!</td></tr>',
                );
                return;
            }

            for (var i = 0; i < filteredDepartments.length; i++) {
                $(".department-table-body").append(`<tr>
                            <td>${filteredDepartments[i].id}</td>
                            <td>${filteredDepartments[i].name}</td>
                            <td>
                                <a class="btn btn-warning" data-toggle="modal" href="#modal-id" onclick="editDepartment(${filteredDepartments[i].id})">
                                    <span class="glyphicon glyphicon-pencil" aria-hidden="true"></span>
                                </a>
                                <button type="button" class="btn btn-danger" onclick="deleteDepartment(${filteredDepartments[i].id})">
                                    <span class="glyphicon glyphicon-trash" aria-hidden="true"></span>
                                </button>
                            </td>
                        </tr>`);
            }
        },
    });
}

// nhấn Enter trong ô search cũng gọi tìm kiếm
$("#inputSearch").on("keypress", function (e) {
    if (e.which === 13) {
        e.preventDefault();
        loadTable();
    }
});

function deleteDepartment(id) {
    var confirm = window.confirm(
        "Bạn có chắc chắn muốn xóa department này không?",
    );
    if (confirm) {
        // call API để xóa dữ liệu
        $.ajax({
            type: "DELETE", // TODO: method (DELETE)
            url: "http://localhost:8082/api/v1/departments/" + id, // TODO: url API xóa department (kèm id)
            // dataType: "JSON", // TODO: dataType (JSON)
            success: function (response) {
                loadTable(); // load lại danh sách department
                alert("Delete successfully!");
            },
            error: function (err) {
                // ko tồn tại
                console.log(err);

                alert("Department not found!");
                loadTable();
            },
        });
    }
}

function create() {
    // - lấy dữ liệu từ ô input
    var v_name = $("#inputName").val();

    // - tạo ra 1 object JS
    var newDepartment = {
        name: v_name,
    };

    // - call api tạo department   JSON
    $.ajax({
        type: "POST", // TODO: method (POST)
        url: "http://localhost:8082/api/v1/departments", // TODO: url API tạo department
        data: JSON.stringify(newDepartment), // chuyển object to json
        contentType: "application/json", // TODO: contentType (application/json)
        success: function (response) {
            // - reset lại các ô input
            resetModal();

            // - đóng modal đi
            $("#modal-id").modal("hide");

            // - gọi đến function loadTable để hiển thị lại ds
            loadTable();

            // thông báo tạo thành công
            alert("Create department successfully!");
        },
    });
}

function editDepartment(id) {
    // get by id
    idUpdate = id; // lưu lại id cần update
    // call api để tìm ra department tương ứng
    $.ajax({
        type: "GET", // TODO: method (GET)
        url: "http://localhost:8082/api/v1/departments/" + id, // TODO: url API lấy 1 department (kèm id)
        dataType: "JSON", // TODO: dataType (JSON)
        success: function (response) {
            // tồn tại
            $("#inputName").val(response.name);
        },
        error: function (err) {
            // ko tồn tại
            alert("Department not found!");
            $("#modal-id").modal("hide");
            loadTable();
        },
    });
}

function update() {
    // - lấy dữ liệu từ ô input
    var v_name = $("#inputName").val();

    var updateDepartment = {
        name: v_name,
    };

    // call API update department
    $.ajax({
        type: "PUT", // TODO: method (PUT)
        url: "http://localhost:8082/api/v1/departments/" + idUpdate, // TODO: url API update department (kèm id)
        data: JSON.stringify(updateDepartment),
        contentType: "application/json", // TODO: contentType (application/json)
        success: function (response) {
            // - reset lại các ô input
            resetModal();

            // - đóng modal đi
            $("#modal-id").modal("hide");

            // thông báo update thành công
            alert("Update department successfully!");

            // - gọi đến function loadTable để hiển thị lại ds
            loadTable();
        },
    });
}

function resetModal() {
    $("#inputName").val("");
    idUpdate = -1; // reset lại idUpdate
}

// khi đóng modal thì reset lại các ô input
$("#modal-id").on("hidden.bs.modal", function () {
    resetModal();
});

// khi mở modal thì hiển thị title tương ứng Create/Update department
$("#modal-id").on("show.bs.modal", function () {
    $(".modal-title").empty(); // xóa hết nội dung trong modal-title
    $(".modal-title").append(
        idUpdate === -1 ? "Create department" : "Update department",
    ); // nếu idUpdate = -1 thì hiển thị Create department, ngược lại hiển thị Update department
});

// create + update
function save() {
    console.log(idUpdate);

    if (idUpdate === -1) {
        create();
    } else {
        update();
    }
}