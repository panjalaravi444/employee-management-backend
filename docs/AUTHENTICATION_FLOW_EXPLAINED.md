# Authentication Flow Explained

This document provides a comprehensive explanation of how authentication works in the Employee Management System, including password handling, BCrypt encoding, and the complete validation process.

## Table of Contents

1. [Overview](#overview)
2. [How Backend Receives Credentials](#how-backend-receives-credentials)
3. [Password Storage in Database](#password-storage-in-database)
4. [Base64 vs BCryptPasswordEncoder](#base64-vs-bcryptpasswordencoder)
5. [BCrypt Validation Process](#bcrypt-validation-process)
6. [Complete Authentication Flow](#complete-authentication-flow)
7. [Security Best Practices](#security-best-practices)

---

## Overview

The authentication system uses:
- **Spring Security** for authentication and authorization
- **JWT (JSON Web Tokens)** for stateless session management
- **BCryptPasswordEncoder** for secure password hashing
- **REST API** endpoints for login operations

---

## How Backend Receives Credentials

### Frontend to Backend Communication

When a user logs in from the frontend:

```json
POST /v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "plain_password"
}
```

### Backend Reception

The backend receives credentials through the `AuthController.login()` method:

```java
@PostMapping("/login")
public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest authRequest) {
    // authRequest.getUsername() = "admin"
    // authRequest.getPassword() = "plain_password" (plain text string)
    
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            authRequest.getUsername(), 
            authRequest.getPassword()
        )
    );
    // ... rest of the code
}
```

**Key Points:**
- Password is received as a **plain string** from frontend
- It's wrapped in `AuthRequest` DTO
- Spring Security handles the actual validation internally
- The password is never stored as plain text

---

## Password Storage in Database

### User Entity Structure

```java
@Entity
@Table(name = "users")
public class User implements UserDetails {
    private String username;
    private String password;  // Stores BCrypt-encoded hash, not plain text
    private Set<String> roles;
    // ...
}
```

### Password Encoding During Registration

When a user is created/registered:

```java
// During user registration/creation
String plainPassword = "plain_password";
String encodedPassword = passwordEncoder.encode(plainPassword);
// Result: "$2a$10$IPoHg3kqzqtXQTPzGRAh3.MG06z6lzbXkbABG3WYFKn9I0B8cMVD2"

user.setPassword(encodedPassword);
userRepository.save(user);
```

**Database Storage:**
- Password is stored as a **BCrypt-encoded string** (60 characters)
- Example: `$2a$10$IPoHg3kqzqtXQTPzGRAh3.MG06z6lzbXkbABG3WYFKn9I0B8cMVD2`
- Never stored as plain text

---

## Base64 vs BCryptPasswordEncoder

### Critical Differences

| Feature | Base64 Encoding | BCryptPasswordEncoder |
|---------|----------------|----------------------|
| **Purpose** | Encode binary data for transmission | Hash passwords for secure storage |
| **Reversibility** | Reversible (can decode) | One-way (cannot reverse) |
| **Security** | No security (anyone can decode) | Secure (designed for passwords) |
| **Output** | Same output for same input | Different output each time (due to salt) |
| **Example** | `"password"` → `"cGFzc3dvcmQ="` | `"password"` → `$2a$10$N9qo8uLOickgx2ZMRZoMy...` |
| **Use Case** | Encoding images, binary data | Storing passwords securely |

### Base64 Encoding Example

```java
String plain = "password";
String base64 = Base64.getEncoder().encodeToString(plain.getBytes());
// Result: "cGFzc3dvcmQ="

// Can be decoded back
String decoded = new String(Base64.getDecoder().decode(base64));
// Result: "password"
```

**⚠️ Warning:** Never use Base64 for password storage! Anyone can decode it.

### BCrypt Encoding Example

```java
String plain = "password";
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
String hash1 = encoder.encode(plain);
// Result: "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"

String hash2 = encoder.encode(plain);
// Result: "$2a$10$uE1J1zPXR0zJ6ZQYvNqYxOqZ5X8Y9Z0X1Y2Z3Z4Z5Z6Z7Z8Z9Z0Z1"

// Different output each time due to random salt!

// But both validate correctly
encoder.matches(plain, hash1); // true
encoder.matches(plain, hash2); // true
```

**✅ Correct:** Use BCrypt for password storage (one-way, secure).

---

## BCrypt Validation Process

### BCrypt Hash Structure

A BCrypt hash has the following structure:

```
$2a$10$IPoHg3kqzqtXQTPzGRAh3.MG06z6lzbXkbABG3WYFKn9I0B8cMVD2
│ │ │ │                    │
│ │ │ │                    └─ Hash value (31 chars)
│ │ │ └─────────────────────── Salt (22 chars)
│ │ └───────────────────────── Cost factor (10 = 2^10 rounds)
│ └───────────────────────────── Algorithm version (2a)
└─────────────────────────────── Prefix
```

### Step-by-Step Validation

**Given:**
- Username: `admin`
- Client sends: `{"username": "admin", "password": "plain_password"}`
- Database stores: `$2a$10$IPoHg3kqzqtXQTPzGRAh3.MG06z6lzbXkbABG3WYFKn9I0B8cMVD2`

**Validation Flow:**

```
┌─────────────────────────────────────────────────────────────┐
│ 1. Client sends credentials                                  │
│    POST /v1/auth/login                                      │
│    { "username": "admin", "password": "plain_password" }    │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. Spring Security loads user from database                  │
│    - Finds user with username "admin"                        │
│    - Retrieves stored BCrypt hash:                          │
│      $2a$10$IPoHg3kqzqtXQTPzGRAh3.MG06z6lzbXkbABG3WYFKn9I0B8cMVD2 │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. BCrypt extracts components from stored hash               │
│    - Algorithm: $2a$                                         │
│    - Cost factor: 10 (2^10 = 1024 rounds)                   │
│    - Salt: IPoHg3kqzqtXQTPzGRAh3.                            │
│    - Stored hash: MG06z6lzbXkbABG3WYFKn9I0B8cMVD2            │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. BCrypt hashes incoming plain password                    │
│    - Uses EXTRACTED salt: IPoHg3kqzqtXQTPzGRAh3.            │
│    - Uses EXTRACTED cost factor: 10                          │
│    - Hashes "plain_password" with salt                       │
│    - Runs 1024 rounds of hashing                             │
│    - Produces: new_hash                                      │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│ 5. Comparison                                                │
│    if (new_hash == stored_hash)                              │
│        → Authentication SUCCESS                              │
│    else                                                       │
│        → Authentication FAILURE                              │
└─────────────────────────────────────────────────────────────┘
```

### Why Same Password Produces Different Hashes

```
First encoding of "password":
  Salt: abc123...  → Hash: $2a$10$abc123...XYZ
Second encoding of "password":
  Salt: def456...  → Hash: $2a$10$def456...ABC
```

- BCrypt generates a **random salt** each time
- Salt is embedded in the final hash
- During validation, BCrypt extracts the salt and uses it
- This prevents rainbow table attacks

---

## Complete Authentication Flow

### High-Level Architecture

```
┌─────────────┐         HTTP POST          ┌──────────────────┐
│   Frontend  │ ──────────────────────────> │   AuthController │
│  (React/    │    /v1/auth/login          │                  │
│   Angular)  │  {username, password}      │                  │
└─────────────┘                            └────────┬─────────┘
                                                     │
                                                     ▼
                                          ┌────────────────────┐
                                          │ Authentication    │
                                          │ Manager            │
                                          └────────┬───────────┘
                                                   │
                                                   ▼
                                        ┌──────────────────────┐
                                        │ UserDetailsServiceImpl│
                                        │ (loads user from DB) │
                                        └──────────┬───────────┘
                                                   │
                                                   ▼
                                        ┌──────────────────────┐
                                        │ BCryptPasswordEncoder│
                                        │ (validates password) │
                                        └──────────┬───────────┘
                                                   │
                              ┌────────────────────┴────────────────────┐
                              │                                         │
                              ▼                                         ▼
                    ┌─────────────────┐                    ┌─────────────────┐
                    │   SUCCESS       │                    │    FAILURE      │
                    │                 │                    │                 │
                    │ Generate JWT    │                    │ Return 401      │
                    │ Return token    │                    │ Unauthorized    │
                    └─────────────────┘                    └─────────────────┘
```

### Detailed Sequence Diagram

```
Client                    AuthController          AuthManager       UserDetailsService        BCrypt        Database
  │                            │                       │                    │                   │              │
  │ POST /login               │                       │                    │                   │              │
  │ {username, password} ────>│                       │                    │                   │              │
  │                            │                       │                    │                   │              │
  │                            │ authenticate()       │                    │                   │              │
  │                            │─────────────────────>│                    │                   │              │
  │                            │                       │                    │                   │              │
  │                            │                       │ loadUserByUsername()│                │              │
  │                            │                       │───────────────────>│                   │              │
  │                            │                       │                    │                   │              │
  │                            │                       │                    │ findByUsername()  │              │
  │                            │                       │                    │───────────────────>│              │
  │                            │                       │                    │                   │              │
  │                            │                       │                    │<───────────────────│              │
  │                            │                       │                    │ User entity        │              │
  │                            │                       │                    │ (with encoded pwd) │              │
  │                            │                       │<───────────────────│                   │              │
  │                            │                       │                    │                   │              │
  │                            │                       │ matches(plain,     │                   │              │
  │                            │                       │   encoded)         │                   │              │
  │                            │                       │──────────────────────────────────────────>│              │
  │                            │                       │                    │                   │              │
  │                            │                       │<──────────────────────────────────────────│              │
  │                            │                       │ true/false         │                   │              │
  │                            │                       │                    │                   │              │
  │                            │<─────────────────────│ Authentication      │                   │              │
  │                            │                       │ object             │                   │              │
  │                            │                       │                    │                   │              │
  │                            │ generateToken()       │                    │                   │              │
  │                            │──────────────────────────────────────────────────────────────────>│              │
  │                            │                       │                    │                   │              │
  │                            │<──────────────────────────────────────────────────────────────────│ JWT token    │
  │                            │                       │                    │                   │              │
  │<───────────────────────────│ AuthResponse          │                    │                   │              │
  │    {token, username}       │                       │                    │                   │              │
  │                            │                       │                    │                   │              │
```

### Code Flow Breakdown

#### 1. Request Reception (AuthController.java)

```java
@PostMapping("/login")
public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest authRequest) {
    // Step 1: Receive plain credentials
    String username = authRequest.getUsername();  // "admin"
    String password = authRequest.getPassword();  // "plain_password"
    
    // Step 2: Delegate to AuthenticationManager
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(username, password)
    );
    
    // Step 3: Generate JWT token on success
    UserDetails userDetails = (UserDetails) authentication.getPrincipal();
    String token = jwtUtil.generateToken(userDetails);
    
    // Step 4: Return token to client
    return ResponseEntity.ok(new AuthResponse(token, userDetails.getUsername()));
}
```

#### 2. User Loading (UserDetailsServiceImpl.java)

```java
@Override
public UserDetails loadUserByUsername(String username) {
    // Load user from database
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    
    // Return user with encoded password
    return user;  // User implements UserDetails
}
```

#### 3. Password Validation (Spring Security Internal)

```java
// Spring Security's DaoAuthenticationProvider does this internally:
public boolean authenticate(String plainPassword, String encodedPassword) {
    // Extract salt from encoded password
    String salt = extractSalt(encodedPassword);
    int cost = extractCost(encodedPassword);
    
    // Hash plain password with same salt and cost
    String computedHash = hashWithSalt(plainPassword, salt, cost);
    
    // Compare hashes
    return computedHash.equals(encodedPassword);
}
```

#### 4. Password Encoder Configuration (SecurityConfig.java)

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
    // This bean is used by Spring Security for:
    // - Encoding passwords during registration
    // - Validating passwords during login
}
```

---

## Security Best Practices

### ✅ DO

- Use BCrypt or similar strong hashing algorithms (Argon2, Scrypt, PBKDF2)
- Store only hashed passwords in database
- Use HTTPS for all authentication requests
- Implement rate limiting on login endpoints
- Use JWT with proper expiration times
- Validate input on both client and server side

### ❌ DON'T

- Store passwords as plain text
- Use reversible encoding (Base64) for passwords
- Send passwords in URL parameters
- Implement custom encryption algorithms
- Hardcode passwords in code
- Log passwords in any form

### Password Strength Requirements

- Minimum 8 characters
- Mix of uppercase, lowercase, numbers, special characters
- Avoid common passwords
- Implement password strength validation

### JWT Security

- Set reasonable expiration time (e.g., 15-30 minutes)
- Use strong secret key for signing
- Store JWT securely (HttpOnly cookies or secure storage)
- Implement refresh token mechanism
- Validate JWT on every protected request

---

## Summary

1. **Password Reception:** Backend receives password as plain string from frontend
2. **Password Storage:** Database stores BCrypt-encoded hash (60 characters)
3. **Validation Process:** BCrypt extracts salt from stored hash, hashes incoming password with same salt, and compares
4. **Security:** BCrypt is one-way, uses salt, and is designed specifically for password security
5. **Base64 vs BCrypt:** Base64 is reversible encoding (not secure), BCrypt is one-way hashing (secure)

The authentication flow ensures that even if the database is compromised, attackers cannot retrieve original passwords due to BCrypt's one-way hashing with salt.
