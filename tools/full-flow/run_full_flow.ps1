$ErrorActionPreference = "Stop"

$workspace = "D:\job\KhoaHocOnl-main"
$baseUrl = "http://127.0.0.1:8080"
$dbName = "webkhoahocon"
$mysqlJar = "C:\Users\ACER\.m2\repository\com\mysql\mysql-connector-j\9.6.0\mysql-connector-j-9.6.0.jar"
$cryptoJar = "C:\Users\ACER\.m2\repository\org\springframework\security\spring-security-crypto\7.0.3\spring-security-crypto-7.0.3.jar"
$springCoreJar = "C:\Users\ACER\.m2\repository\org\springframework\spring-core\7.0.3\spring-core-7.0.3.jar"
$springJclJar = "C:\Users\ACER\.m2\repository\org\springframework\spring-jcl\6.2.3\spring-jcl-6.2.3.jar"
$backendJar = Join-Path $workspace "BackEnd_SpringBoot\target\BackEnd-0.0.1-SNAPSHOT.jar"
$resultPath = Join-Path $workspace "result.md"
$createDbClassPath = (Join-Path $workspace "tools\full-flow")
$seedClassPath = "$createDbClassPath;$mysqlJar;$cryptoJar;$springCoreJar;$springJclJar"
$momoAccessKey = "F8BBA842ECF85"
$momoSecretKey = "K951B6PE1waDMi640xX08PD3vg6EkVlz"
$momoPartnerCode = "MOMO"
$momoRequestType = "payWithMethod"

$resultLines = New-Object System.Collections.Generic.List[string]

function Add-Line {
    param([string]$Text = "")
    $script:resultLines.Add($Text)
}

function Start-Section {
    param([string]$Title)
    Add-Line ""
    Add-Line "## $Title"
    Add-Line ""
}

function Read-ResponseContent {
    param([object]$Response)
    if ($null -eq $Response) {
        return ""
    }

    if ($Response.PSObject.Properties.Name -contains "Content" -and $null -ne $Response.Content) {
        return [string]$Response.Content
    }

    try {
        $stream = $Response.GetResponseStream()
        if ($null -eq $stream) {
            return ""
        }
        $reader = New-Object System.IO.StreamReader($stream)
        return $reader.ReadToEnd()
    } catch {
        return ""
    }
}

function Try-ParseJson {
    param([string]$Text)
    if ([string]::IsNullOrWhiteSpace($Text)) {
        return $null
    }
    try {
        return $Text | ConvertFrom-Json
    } catch {
        return $null
    }
}

function Resolve-ResponseJson {
    param([object]$StepResult)
    if ($null -ne $StepResult -and $null -ne $StepResult.Json) {
        return $StepResult.Json
    }
    if ($null -ne $StepResult) {
        return Try-ParseJson $StepResult.BodyText
    }
    return $null
}

function Compress-BodyPreview {
    param([string]$Text)
    if ([string]::IsNullOrWhiteSpace($Text)) {
        return "(empty)"
    }
    $singleLine = ($Text -replace "\r", " " -replace "\n", " ").Trim()
    if ($singleLine.Length -gt 300) {
        return $singleLine.Substring(0, 300) + "..."
    }
    return $singleLine
}

function Convert-HeadersToMarkdown {
    param([hashtable]$Headers)
    if ($null -eq $Headers -or $Headers.Count -eq 0) {
        return "(none)"
    }
    $pairs = @()
    foreach ($entry in $Headers.GetEnumerator() | Sort-Object Name) {
        $pairs += "$($entry.Name): $($entry.Value)"
    }
    return ($pairs -join "; ")
}

function Invoke-ApiStep {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Path,
        [hashtable]$Headers = @{},
        [object]$Body = $null,
        [int[]]$ExpectedStatus = @(200)
    )

    $uri = "$baseUrl$Path"
    $bodyText = $null
    if ($null -ne $Body) {
        $bodyText = $Body | ConvertTo-Json -Depth 20 -Compress
    }

    $statusCode = 0
    $responseText = ""

    try {
        if ($null -ne $bodyText) {
            $response = Invoke-WebRequest -Uri $uri -Method $Method -Headers $Headers -Body $bodyText -ContentType "application/json; charset=utf-8" -UseBasicParsing
        } else {
            $response = Invoke-WebRequest -Uri $uri -Method $Method -Headers $Headers -UseBasicParsing
        }
        $statusCode = [int]$response.StatusCode
        $responseText = Read-ResponseContent $response
    } catch {
        $webResponse = $_.Exception.Response
        if ($null -ne $webResponse) {
            try {
                $statusCode = [int]$webResponse.StatusCode.value__
            } catch {
                $statusCode = 0
            }
            $responseText = Read-ResponseContent $webResponse
        } else {
            $responseText = $_.Exception.Message
        }
    }

    $ok = $ExpectedStatus -contains $statusCode

    Add-Line "### $Name"
    Add-Line ""
    Add-Line "- Method: ``$Method``"
    Add-Line "- URL: ``$uri``"
    Add-Line "- Headers: $(Convert-HeadersToMarkdown $Headers)"
    Add-Line "- Body: ``$(if ($null -ne $bodyText) { $bodyText } else { '(none)' })``"
    Add-Line "- Expected: ``$($ExpectedStatus -join ', ')``"
    Add-Line "- Actual: ``$statusCode``"
    Add-Line "- Result: ``$(if ($ok) { 'PASS' } else { 'FAIL' })``"
    Add-Line "- Response preview: ``$(Compress-BodyPreview $responseText)``"
    Add-Line ""

    return [pscustomobject]@{
        Name = $Name
        StatusCode = $statusCode
        Ok = $ok
        BodyText = $responseText
        Json = Try-ParseJson $responseText
        Uri = $uri
        Method = $Method
    }
}

function Get-JwtPayload {
    param([string]$Token)
    $parts = $Token.Split(".")
    if ($parts.Length -lt 2) {
        return $null
    }

    $payload = $parts[1].Replace("-", "+").Replace("_", "/")
    switch ($payload.Length % 4) {
        2 { $payload += "==" }
        3 { $payload += "=" }
    }

    $json = [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String($payload))
    return Try-ParseJson $json
}

function Get-MomoSignature {
    param([hashtable]$Fields)
    $keys = @(
        "accessKey",
        "amount",
        "extraData",
        "message",
        "orderId",
        "orderInfo",
        "orderType",
        "partnerCode",
        "payType",
        "requestId",
        "responseTime",
        "resultCode",
        "transId"
    )
    $pairs = @()
    foreach ($key in $keys) {
        $pairs += "$key=$($Fields[$key])"
    }
    $raw = $pairs -join "&"
    $hmac = [System.Security.Cryptography.HMACSHA256]::new([System.Text.Encoding]::UTF8.GetBytes($momoSecretKey))
    $hashBytes = $hmac.ComputeHash([System.Text.Encoding]::UTF8.GetBytes($raw))
    return (($hashBytes | ForEach-Object { $_.ToString("x2") }) -join "")
}

function Wait-ForBackend {
    param([System.Diagnostics.Process]$Process)
    $deadline = (Get-Date).AddSeconds(120)
    while ((Get-Date) -lt $deadline) {
        try {
            $response = Invoke-WebRequest -Uri "$baseUrl/api/courses" -Method GET -UseBasicParsing -TimeoutSec 3
            if ([int]$response.StatusCode -eq 200) {
                return
            }
        } catch {
        }
        Start-Sleep -Seconds 3
    }
    if ($null -ne $Process -and $Process.HasExited) {
        throw "Backend process exited before port 8080 became ready."
    }
    throw "Timed out waiting for backend at $baseUrl."
}

function Run-JavaClass {
    param([string]$ClassName, [string]$ClassPath)
    $output = & "D:\JDK\bin\java.exe" -cp $ClassPath $ClassName localhost 3306 root 123456 $dbName
    if ($LASTEXITCODE -ne 0) {
        throw "Java helper $ClassName failed with exit code $LASTEXITCODE."
    }
    return $output
}

function Parse-KeyValueOutput {
    param([string[]]$Lines)
    $map = @{}
    foreach ($line in $Lines) {
        if ($line -match "=") {
            $parts = $line.Split("=", 2)
            $map[$parts[0]] = $parts[1]
        }
    }
    return $map
}

$backendProcess = $null
try {
    Add-Line "# API Full Flow Result"
    Add-Line ""
    Add-Line "- Generated at: ``$((Get-Date).ToString("yyyy-MM-dd HH:mm:ss"))``"
    Add-Line "- Base URL: ``$baseUrl``"
    Add-Line "- Database: ``$dbName``"
    Add-Line "- Test mode: deterministic local API flow with admin-created pending MoMo order + signed IPN callback"
    Add-Line ""

    Start-Section "Environment Bootstrap"
    Run-JavaClass -ClassName "CreateDatabase" -ClassPath "$createDbClassPath;$mysqlJar" | Out-Null
    Add-Line "- Database bootstrap: ``PASS``"

    $psi = New-Object System.Diagnostics.ProcessStartInfo
    $psi.FileName = "D:\JDK\bin\java.exe"
    $psi.Arguments = "-jar `"$backendJar`" --server.port=8080 --spring.datasource.url=jdbc:mysql://localhost:3306/${dbName}?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true --spring.datasource.username=root --spring.datasource.password=123456 --spring.jpa.hibernate.ddl-auto=update --payment.pending-order-check-delay-ms=3600000"
    $psi.UseShellExecute = $false
    $psi.CreateNoWindow = $true
    $backendProcess = [System.Diagnostics.Process]::Start($psi)
    Wait-ForBackend -Process $backendProcess
    Add-Line "- Backend startup: ``PASS``"

    $seedOutput = Run-JavaClass -ClassName "SeedApiTestData" -ClassPath $seedClassPath
    $seed = Parse-KeyValueOutput $seedOutput
    Add-Line "- Seed data: ``PASS``"
    Add-Line "- Seed accounts: ``api.admin@example.com / Admin123!`` and ``api.student@example.com / Student123!``"
    Add-Line "- Seed course ids: starter=``$($seed.freeCourseId)`` payment=``$($seed.paidCourseId)``"

    Start-Section "Public APIs"
    $publicCategories = Invoke-ApiStep -Name "Public categories list" -Method "GET" -Path "/api/categories" -ExpectedStatus @(200)
    $publicCourses = Invoke-ApiStep -Name "Public course list with enrollment count" -Method "GET" -Path "/api/courses/with-enrollment-count" -ExpectedStatus @(200)
    $publicSearch = Invoke-ApiStep -Name "Public search by category and keyword" -Method "GET" -Path "/api/courses/search?categoryId=$($seed.subCategoryId)&keyword=API&sortBy=price-asc" -ExpectedStatus @(200)

    Start-Section "Authentication"
    $studentLogin = Invoke-ApiStep -Name "Student login" -Method "POST" -Path "/api/auth/login" -Body @{
        email = $seed.studentEmail
        password = $seed.studentPassword
    } -ExpectedStatus @(200)
    $adminLogin = Invoke-ApiStep -Name "Admin login" -Method "POST" -Path "/api/auth/login" -Body @{
        email = $seed.adminEmail
        password = $seed.adminPassword
    } -ExpectedStatus @(200)

    $studentLoginData = Resolve-ResponseJson $studentLogin
    $adminLoginData = Resolve-ResponseJson $adminLogin
    $studentToken = [string]$studentLoginData.token
    $adminToken = [string]$adminLoginData.token
    $studentId = [int]$studentLoginData.user.id
    $adminId = [int]$adminLoginData.user.id
    $studentJwtPayload = Get-JwtPayload $studentToken
    $adminJwtPayload = Get-JwtPayload $adminToken
    $studentHeaders = @{ Authorization = "Bearer $studentToken" }
    $adminHeaders = @{ Authorization = "Bearer $adminToken" }

    Add-Line "- Student token payload: ``$(($studentJwtPayload | ConvertTo-Json -Compress))``"
    Add-Line "- Admin token payload: ``$(($adminJwtPayload | ConvertTo-Json -Compress))``"
    Add-Line ""

    Start-Section "Security Checks"
    $unauthorizedMyOrders = Invoke-ApiStep -Name "No token on GET /api/orders/my" -Method "GET" -Path "/api/orders/my" -ExpectedStatus @(401)
    $studentBlockedOrders = Invoke-ApiStep -Name "Student blocked from GET /api/orders" -Method "GET" -Path "/api/orders" -Headers $studentHeaders -ExpectedStatus @(403)
    $studentBlockedCourseCreate = Invoke-ApiStep -Name "Student blocked from POST /api/courses" -Method "POST" -Path "/api/courses" -Headers $studentHeaders -Body @{
        courseName = "Forbidden Course"
        description = "Should be forbidden"
        category = @{ id = [int]$seed.subCategoryId }
        price = 123000
        image = "src/assets/img/forbidden.png"
    } -ExpectedStatus @(403)
    $studentBlockedWishlistPeek = Invoke-ApiStep -Name "Student blocked from GET another user's wishlist" -Method "GET" -Path "/api/wishlists/user/$adminId" -Headers $studentHeaders -ExpectedStatus @(403)

    Start-Section "Admin CRUD Flow"
    $runSuffix = Get-Random -Minimum 1000 -Maximum 9999
    $tempCategoryName = "API Admin Temp Category $runSuffix"
    $tempCourseName = "API Admin Temp Course $runSuffix"
    $tempLessonName = "API Admin Temp Lesson $runSuffix"

    $createdCategory = Invoke-ApiStep -Name "Admin creates category" -Method "POST" -Path "/api/categories" -Headers $adminHeaders -Body @{
        categoryName = $tempCategoryName
        parent = @{ id = [int]$seed.rootCategoryId }
    } -ExpectedStatus @(200)
    $createdCategoryId = [int](Resolve-ResponseJson $createdCategory).id

    $createdCourse = Invoke-ApiStep -Name "Admin creates course" -Method "POST" -Path "/api/courses" -Headers $adminHeaders -Body @{
        courseName = $tempCourseName
        description = "Admin CRUD verification course"
        category = @{ id = $createdCategoryId }
        price = 199000
        image = "src/assets/img/api-admin-temp.png"
    } -ExpectedStatus @(200)
    $createdCourseId = [int](Resolve-ResponseJson $createdCourse).id

    $createdLesson = Invoke-ApiStep -Name "Admin creates lesson" -Method "POST" -Path "/api/lessons" -Headers $adminHeaders -Body @{
        course = @{ id = $createdCourseId }
        lessonTitle = $tempLessonName
        videoURL = "api-admin-temp.mp4"
        duration = 900
        orderIndex = 1
    } -ExpectedStatus @(200)
    $createdLessonId = [int](Resolve-ResponseJson $createdLesson).id

    $updatedLesson = Invoke-ApiStep -Name "Admin updates lesson" -Method "PUT" -Path "/api/lessons/$createdLessonId" -Headers $adminHeaders -Body @{
        course = @{ id = $createdCourseId }
        lessonTitle = "API Admin Temp Lesson Updated"
        videoURL = "api-admin-temp-updated.mp4"
        duration = 950
        orderIndex = 1
    } -ExpectedStatus @(200)

    $updatedCourse = Invoke-ApiStep -Name "Admin updates course" -Method "PUT" -Path "/api/courses/$createdCourseId" -Headers $adminHeaders -Body @{
        courseName = "$tempCourseName Updated"
        description = "Updated admin CRUD verification course"
        category = @{ id = $createdCategoryId }
        price = 219000
        image = "src/assets/img/api-admin-temp-updated.png"
    } -ExpectedStatus @(200)

    $updatedCategory = Invoke-ApiStep -Name "Admin updates category" -Method "PUT" -Path "/api/categories/$createdCategoryId" -Headers $adminHeaders -Body @{
        categoryName = "$tempCategoryName Updated"
        parent = @{ id = [int]$seed.rootCategoryId }
    } -ExpectedStatus @(200)

    Start-Section "Student Wishlist Flow"
    $wishlistCreate = Invoke-ApiStep -Name "Student adds starter course to wishlist" -Method "POST" -Path "/api/wishlists" -Headers $studentHeaders -Body @{
        user = @{ id = $studentId }
        course = @{ id = [int]$seed.freeCourseId }
    } -ExpectedStatus @(200)
    $wishlistId = [int](Resolve-ResponseJson $wishlistCreate).id

    $wishlistDuplicate = Invoke-ApiStep -Name "Student duplicate wishlist add" -Method "POST" -Path "/api/wishlists" -Headers $studentHeaders -Body @{
        user = @{ id = $studentId }
        course = @{ id = [int]$seed.freeCourseId }
    } -ExpectedStatus @(409)

    $wishlistList = Invoke-ApiStep -Name "Student gets own wishlist" -Method "GET" -Path "/api/wishlists/user/$studentId" -Headers $studentHeaders -ExpectedStatus @(200)

    Start-Section "Payment, Order, Enrollment, Progress"
    $momoOrderCode = "API_TEST_ORDER_$(Get-Random -Minimum 1000 -Maximum 9999)"
    $momoRequestId = "API_TEST_REQ_$(Get-Random -Minimum 1000 -Maximum 9999)"
    $createdOrder = Invoke-ApiStep -Name "Admin creates pending order for student" -Method "POST" -Path "/api/orders" -Headers $adminHeaders -Body @{
        user = @{ id = $studentId }
        orderDate = (Get-Date).ToString("yyyy-MM-ddTHH:mm:ss")
        totalAmount = 149000
        status = "PENDING"
        notes = "provider=MOMO;momoOrderId=$momoOrderCode;requestId=$momoRequestId;status=PENDING;tag=API_TEST"
    } -ExpectedStatus @(200)
    $orderId = [int](Resolve-ResponseJson $createdOrder).id

    $createdOrderDetail = Invoke-ApiStep -Name "Admin creates order detail for payment course" -Method "POST" -Path "/api/order-details" -Headers $adminHeaders -Body @{
        order = @{ id = $orderId }
        course = @{ id = [int]$seed.paidCourseId }
    } -ExpectedStatus @(200)

    $studentOwnOrder = Invoke-ApiStep -Name "Student gets own pending order" -Method "GET" -Path "/api/orders/$orderId" -Headers $studentHeaders -ExpectedStatus @(200)

    $responseTime = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds().ToString()
    $ipnBody = @{
        partnerCode = $momoPartnerCode
        accessKey = $momoAccessKey
        requestId = $momoRequestId
        amount = "149000"
        orderId = $momoOrderCode
        orderInfo = "API TEST PAYMENT"
        orderType = $momoRequestType
        transId = "470000001"
        resultCode = "0"
        message = "Successful."
        payType = "qr"
        responseTime = $responseTime
        extraData = ""
    }
    $ipnBody.signature = Get-MomoSignature $ipnBody

    $paymentIpn = Invoke-ApiStep -Name "Public MoMo IPN callback marks order SUCCESS" -Method "POST" -Path "/api/payment/momo/ipn" -Body $ipnBody -ExpectedStatus @(200)
    $studentOwnOrders = Invoke-ApiStep -Name "Student gets my orders after callback" -Method "GET" -Path "/api/orders/my" -Headers $studentHeaders -ExpectedStatus @(200)
    $studentOrderDetails = Invoke-ApiStep -Name "Student gets own order details" -Method "GET" -Path "/api/order-details/order/$orderId" -Headers $studentHeaders -ExpectedStatus @(200)
    $studentEnrollment = Invoke-ApiStep -Name "Student gets enrollment for paid course" -Method "GET" -Path "/api/enrollments/user/$studentId/course/$($seed.paidCourseId)" -Headers $studentHeaders -ExpectedStatus @(200)
    $enrollmentId = [int](Resolve-ResponseJson $studentEnrollment).id

    $paidCourseLessons = Invoke-ApiStep -Name "Student gets ordered lessons for paid course" -Method "GET" -Path "/api/lessons/course/$($seed.paidCourseId)/ordered" -ExpectedStatus @(200)
    $lessonItems = $paidCourseLessons.Json
    if ($null -eq $lessonItems) {
        $lessonItems = Try-ParseJson $paidCourseLessons.BodyText
    }
    if ($lessonItems -isnot [System.Array]) {
        $lessonItems = @($lessonItems)
    }
    if ($lessonItems.Count -lt 1) {
        throw "No lessons returned for paid course $($seed.paidCourseId). Body: $($paidCourseLessons.BodyText)"
    }
    $paidLessonId = [int]$lessonItems[0].id

    $progressCreate = Invoke-ApiStep -Name "Student creates lesson progress" -Method "POST" -Path "/api/lesson-progress" -Headers $studentHeaders -Body @{
        enrollment = @{ id = $enrollmentId }
        lesson = @{ id = $paidLessonId }
        watchedPercentage = 25
        isCompleted = $false
    } -ExpectedStatus @(200)
    $progressId = [int](Resolve-ResponseJson $progressCreate).id

    $progressUpdate = Invoke-ApiStep -Name "Student updates lesson progress" -Method "PUT" -Path "/api/lesson-progress/$progressId" -Headers $studentHeaders -Body @{
        enrollment = @{ id = $enrollmentId }
        lesson = @{ id = $paidLessonId }
        watchedPercentage = 100
        isCompleted = $true
    } -ExpectedStatus @(200)

    $progressList = Invoke-ApiStep -Name "Student gets progress by enrollment" -Method "GET" -Path "/api/lesson-progress/enrollment/$enrollmentId" -Headers $studentHeaders -ExpectedStatus @(200)

    Start-Section "Review Flow"
    $reviewCreate = Invoke-ApiStep -Name "Student creates review" -Method "POST" -Path "/api/reviews" -Headers $studentHeaders -Body @{
        user = @{ id = $studentId }
        course = @{ id = [int]$seed.paidCourseId }
        rating = 5
        comment = "API full flow review"
    } -ExpectedStatus @(200)
    $reviewId = [int](Resolve-ResponseJson $reviewCreate).id

    $reviewSummary = Invoke-ApiStep -Name "Public gets course review summary" -Method "GET" -Path "/api/reviews/course/$($seed.paidCourseId)/summary" -ExpectedStatus @(200)
    $reviewList = Invoke-ApiStep -Name "Public gets course reviews" -Method "GET" -Path "/api/reviews/course/$($seed.paidCourseId)" -ExpectedStatus @(200)

    Start-Section "Admin Monitoring APIs"
    $adminOrders = Invoke-ApiStep -Name "Admin gets all orders" -Method "GET" -Path "/api/orders" -Headers $adminHeaders -ExpectedStatus @(200)
    $adminOrderByStatus = Invoke-ApiStep -Name "Admin gets SUCCESS orders" -Method "GET" -Path "/api/orders/status/SUCCESS" -Headers $adminHeaders -ExpectedStatus @(200)
    $adminOrderDetailsByCourse = Invoke-ApiStep -Name "Admin gets order details by course" -Method "GET" -Path "/api/order-details/course/$($seed.paidCourseId)" -Headers $adminHeaders -ExpectedStatus @(200)
    $adminNonAdminCount = Invoke-ApiStep -Name "Admin gets non-admin user count" -Method "GET" -Path "/api/auth/users/non-admins/count" -Headers $adminHeaders -ExpectedStatus @(200)

    Start-Section "Cleanup APIs"
    $wishlistDelete = Invoke-ApiStep -Name "Student removes wishlist item" -Method "DELETE" -Path "/api/wishlists/$wishlistId" -Headers $studentHeaders -ExpectedStatus @(200)
    $reviewDelete = Invoke-ApiStep -Name "Student deletes own review" -Method "DELETE" -Path "/api/reviews/$reviewId" -Headers $studentHeaders -ExpectedStatus @(200)
    $deleteLesson = Invoke-ApiStep -Name "Admin deletes temp lesson" -Method "DELETE" -Path "/api/lessons/$createdLessonId" -Headers $adminHeaders -ExpectedStatus @(200)
    $deleteCourse = Invoke-ApiStep -Name "Admin deletes temp course" -Method "DELETE" -Path "/api/courses/$createdCourseId" -Headers $adminHeaders -ExpectedStatus @(200)
    $deleteCategory = Invoke-ApiStep -Name "Admin deletes temp category" -Method "DELETE" -Path "/api/categories/$createdCategoryId" -Headers $adminHeaders -ExpectedStatus @(200)

    Start-Section "Summary"
    $passCount = ($resultLines | Where-Object { $_ -match "Result: ``PASS``" }).Count
    $failCount = ($resultLines | Where-Object { $_ -match "Result: ``FAIL``" }).Count
    Add-Line "- Passed checks: ``$passCount``"
    Add-Line "- Failed checks: ``$failCount``"
    Add-Line "- Notes:"
    Add-Line "  - Payment init via ``POST /api/payment/momo/create`` was not used in this deterministic local run because it depends on outbound MoMo access."
    Add-Line "  - Payment success path was verified through admin-created pending order plus signed IPN callback into ``POST /api/payment/momo/ipn``."
    Set-Content -Path $resultPath -Value $resultLines -Encoding UTF8
} catch {
    Start-Section "Script Error"
    Add-Line "- Message: ``$($_.Exception.Message)``"
    Set-Content -Path $resultPath -Value $resultLines -Encoding UTF8
    throw
} finally {
    if ($null -ne $backendProcess -and -not $backendProcess.HasExited) {
        $backendProcess.Kill()
        $backendProcess.WaitForExit()
    }
}
