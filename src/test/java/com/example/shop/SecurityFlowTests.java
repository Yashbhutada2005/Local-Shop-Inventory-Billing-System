package com.example.shop;
import static org.junit.jupiter.api.Assertions.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import com.example.shop.model.Employee;
import com.example.shop.repository.EmployeeRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"spring.datasource.url=jdbc:h2:mem:securitytests;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","shop.admin.password=test-only-pass"})
class SecurityFlowTests {
 @Value("${local.server.port}") int port;
 @Autowired EmployeeRepository employees;
 @Autowired PasswordEncoder encoder;
 String url(String path){return "http://127.0.0.1:"+port+path;}
 HttpResponse<String> get(HttpClient client,String path)throws Exception{return client.send(HttpRequest.newBuilder(URI.create(url(path))).GET().build(),HttpResponse.BodyHandlers.ofString());}
 HttpResponse<String> post(HttpClient client,String path,String body)throws Exception{return client.send(HttpRequest.newBuilder(URI.create(url(path))).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());}
 String token(String html){var matcher=Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(html);assertTrue(matcher.find());return URLEncoder.encode(matcher.group(1),StandardCharsets.UTF_8);}
 @Test void cashierIsRestrictedAndDisabledSessionIsRevoked()throws Exception{
  Employee employee=new Employee();employee.setUsername("testcashier");employee.setPasswordHash(encoder.encode("cashier-pass"));employee.setRole("CASHIER");employee.setActive(true);employees.save(employee);
  var client=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).build();
  assertEquals(302,get(client,"/products").statusCode());
  String csrf=token(get(client,"/login").body());
  assertEquals(403,post(client,"/login","username=testcashier&password=cashier-pass").statusCode());
  assertEquals(302,post(client,"/login","username=testcashier&password=cashier-pass&_csrf="+csrf).statusCode());
  assertEquals(200,get(client,"/products").statusCode());
  assertEquals(403,get(client,"/admin/reports").statusCode());
  assertEquals(403,get(client,"/products/new").statusCode());
  employee.setActive(false);employees.save(employee);
  assertEquals(302,get(client,"/products").statusCode());
  assertEquals(302,get(client,"/sales").statusCode());
 }
 @Test void invalidPasswordDoesNotSignIn()throws Exception{
  var client=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).build();
  String csrf=token(get(client,"/login").body());
  var result=post(client,"/login","username=admin&password=incorrect&_csrf="+csrf);
  assertTrue(result.headers().firstValue("location").orElse("").contains("error"));
  assertEquals(302,get(client,"/products").statusCode());
 }
}
