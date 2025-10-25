# CloudEagle Assessment - Dropbox Business API Integration

### Authentication
In order to get a Client ID and Client Secret, you need to create an OAuth app on the Dropbox App Console (https://www.dropbox.com/developers/apps)

**Authentication type** - OAuth2(Code flow)

**Auth URL**: `https://www.dropbox.com/oauth2/authorize`

**Access Token URL**: `https://api.dropboxapi.com/oauth2/token`

**Refresh Token URL**: `https://api.dropboxapi.com/oauth2/token`

**Client ID/App ID**: [Your App Key from Dropbox App Console]

**Client Secret/App Secret**: [Your App Secret from Dropbox App Console]

**Scopes**: 
- `team_info.read` - Required for team information and plan details
- `members.read` - Required for listing team members
- `team_data.member` - Required for accessing team audit logs and sign-in events

**Redirect URL**: `http://localhost:8080/callback` (or your configured callback URL)

### To get the name of the team/organization
Find the API (or set of APIs) that can be used to get the required data.

**API URL**: `https://api.dropboxapi.com/2/team/get_info`

**Parameters**: None

**Scopes**: `team_info.read`

**Request**: 
```http
POST /2/team/get_info HTTP/1.1
Host: api.dropboxapi.com
Authorization: Bearer <ACCESS_TOKEN>
Content-Type: application/json
```

**Response**:
```json
{
  "name": "Business-App-CloudEagle",
  "team_id": "dbtid:1234567890abcdef",
  "num_licensed_users": 3,
  "num_provisioned_users": 2
}
```

### To get the plan type or the license assigned to account
Find the API (or set of APIs) that can be used to get the required data.

**API URL**: `https://api.dropboxapi.com/2/team/get_info`

**Parameters**: None

**Scopes**: `team_info.read`

**Request**: 
```http
POST /2/team/get_info HTTP/1.1
Host: api.dropboxapi.com
Authorization: Bearer <ACCESS_TOKEN>
Content-Type: application/json
```

**Response**:
```json
{
  "name": "Business-App-CloudEagle",
  "team_id": "dbtid:1234567890abcdef",
  "num_licensed_users": 3,
  "num_provisioned_users": 2
}
```

### To obtain the list of all users in the organization using this app
Find the API (or set of APIs) that can be used to get the required data.

**API URL**: `https://api.dropboxapi.com/2/team/members/list`

**Parameters**: 
- `limit` (optional): Maximum number of results to return (default: 100, max: 1000)

**Scopes**: `members.read`

**Request**: 
```http
POST /2/team/members/list HTTP/1.1
Host: api.dropboxapi.com
Authorization: Bearer <ACCESS_TOKEN>
Content-Type: application/json

{
  "limit": 100
}
```

**Response**:
```json
{
  "members": [
    {
      "profile": {
        "team_member_id": "dbmid:abcd1234567890",
        "email": "manavchauhan2212@gmail.com",
        "email_verified": true,
        "status": {
          ".tag": "active"
        },
        "name": {
          "given_name": "Manav",
          "surname": "Chauhan",
          "familiar_name": "Manav",
          "display_name": "Manav Chauhan"
        },
        "membership_type": {
          ".tag": "full"
        },
        "joined_on": "2025-10-24T10:30:00Z"
      },
      "role": {
        ".tag": "member_only"
      }
    }
  ],
  "cursor": "eyJ0eXBlIjoiY3Vyc29yIiwidmFsdWUiOiIxMjM0NTY3ODkwIn0=",
  "has_more": false
}
```

### To fetch sign-in events of all the users
Find the API (or set of APIs) that can be used to get the required data.

**API URL**: `https://api.dropboxapi.com/2/team_log/get_events`

**Parameters**: 
- `limit` (optional): Maximum number of results to return (default: 100, max: 1000)
- `time` (optional): Time range for events
- `category` (optional): Filter by event category

**Scopes**: `team_data.member`

**Request**: 
```http
POST /2/team_log/get_events HTTP/1.1
Host: api.dropboxapi.com
Authorization: Bearer <ACCESS_TOKEN>
Content-Type: application/json

{
  "limit": 100,
  "category": "logins"
}
```

**Response**:
```json
{
  "events": [
    {
      "event_type": {
        ".tag": "login_success"
      },
      "timestamp": "2025-01-24T08:30:00Z",
      "actor": {
        ".tag": "user",
        "user": {
          "account_id": "dbid:abcd1234567890",
          "email": "manavchauhan2212@gmail.com",
          "display_name": "Manav Chauhan"
        }
      },
      "context": {
        "ip_address": "192.168.1.100",
        "user_agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
      }
    }
  ],
  "cursor": "eyJ0eXBlIjoiY3Vyc29yIiwidmFsdWUiOiIxMjM0NTY3ODkwIn0=",
  "has_more": false
}
```
