# SPRING SECURITY

---

## Spring Security - JWT Token

---

### Dependency

```xml
		<!-- JWT -->
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-api</artifactId>
			<version>0.12.3</version>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-impl</artifactId>
			<version>0.12.3</version>
			<scope>runtime</scope>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-jackson</artifactId>
			<version>0.12.3</version>
			<scope>runtime</scope>
		</dependency>

```

| Token Type              | Description                                                                                                                                                   |
| ----------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Access Token**  | - Short-lived (expires in 15 minutes)<br />- Used for API requests <br />- Sent in every request header<br />- Limited risk if stolen                         |
| **Refresh Token** | - Long-lived (expires in 7 days)<br /> - Used to generate new access tokens <br /> - Stored securely (HttpOnly cookie) <br />- Used after access token expiry |
| **Session Token** | - Represents user session<br />- Stored in database<br />- Can be invalidated (logout) <br />- Tracks login activity                                          |
