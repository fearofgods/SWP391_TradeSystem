<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="tradesys.functions" %>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rút Tiền</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css">
    <style>
        body {
            font-family: 'Roboto', sans-serif;
            background-color: #f8f9fa;
        }

        .container {
            max-width: 500px;
            margin: 0 auto;
            padding: 40px;
            background-color: #fff;
            border-radius: 8px;
            box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
        }

        h2 {
            text-align: center;
            margin-bottom: 30px;
        }

        .form-group {
            margin-bottom: 20px;
        }

        label {
            font-weight: bold;
            color: #555;
        }

        .input-field {
            padding: 12px;
            border: 1px solid #ccc;
            border-radius: 4px;
            font-size: 16px;
            width: 100%;
            box-sizing: border-box;
        }

        button {
            padding: 12px;
            border: none;
            border-radius: 4px;
            background-color: #007bff;
            color: #fff;
            cursor: pointer;
            font-size: 16px;
            width: 100%;
            transition: background-color 0.3s ease;
        }

        button:hover {
            background-color: #0056b3;
        }
    </style>
    <script>
        window.onload = function() {
            var stk = document.getElementById("account_number").value.trim();
            var bank = document.getElementById("bank").value.trim();

            // Kiểm tra xem số tài khoản và ngân hàng có giá trị hay không
            if (stk === "" || bank === "") {
                // Chuyển hướng về trang profile
                window.location.replace("<c:url value='/profile'/>");
            }
        };
    </script>
</head>
<body>
<div class="container mt-5">
    <h2>Rút Tiền</h2>
    <c:if test="${not empty error}">
        <div class="alert alert-danger" role="alert">
                ${error}
        </div>
    </c:if>

    <%-- Hiển thị thông báo thành công nếu có --%>
    <c:if test="${not empty success}">
        <div class="alert alert-success" role="alert">
                ${success}
        </div>
    </c:if>
    <form action="withdraw" method="post" id="withdrawForm" onsubmit="rutTien(event)">
        <div class="form-group">
            <label for="amount">Số Tiền:</label>
            <input type="number" id="amount" name="amount" class="input-field" min="20000" required>
        </div>
        <div class="form-group">
            <label for="account_number">Số Tài Khoản:</label>
            <input type="text" class="input-field" id="account_number" name="account_number" value="${user.account_number}" readonly required>
        </div>
        <div class="form-group">
            <label for="bank">Tên Ngân Hàng:</label>
            <input type="text" class="input-field" id="bank" name="bank" value="${user.bank}" readonly required>
        </div>
        <button type="submit" class="btn btn-primary">Rút Tiền</button>
    </form>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
