# SPRING SECURITY

---


┌─────────────────────────────────────────────────────────┐
│                    TOKEN TYPES                          │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  ACCESS TOKEN (Short-lived)                            │
│  ├─ Expires in 15 minutes                              │
│  ├─ Used for API requests                              │
│  ├─ Included in every request header                   │
│  └─ If stolen, limited damage (short window)           │
│                                                         │
│  REFRESH TOKEN (Long-lived)                            │
│  ├─ Expires in 7 days                                  │
│  ├─ Only used to get new access tokens                 │
│  ├─ Stored securely (HttpOnly cookie)                  │
│  └─ Used when access token expires                     │
│                                                         │
│  SESSION TOKEN (User Session)                          │
│  ├─ Tracks current login session                       │
│  ├─ Stored in database                                 │
│  ├─ Can be invalidated (logout)                        │
│  └─ Tracks when user logged in                         │
│                                                         │
└─────────────────────────────────────────────────────────┘