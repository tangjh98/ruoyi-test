# Proxy Configuration for OpenClaw

## Proxy Setup (for international access)

```bash
# Set proxy
export http_proxy=http://192.168.110.71:1082
export https_proxy=http://192.168.110.71:1082

# After task, unset proxy
unset http_proxy
unset https_proxy
```

## Why This Works

- **Proxy Server**: `192.168.110.71:1082`
- **Bypasses**: DNS filtering and IP blocking
- **Use Case**: When accessing blocked websites (Google, GitHub, etc.)

## Usage Pattern

1. **Before external API calls**: Set proxy
2. **After task**: Unset proxy to restore normal behavior

## Notes

- This proxy is needed for:
  - Google search/news
  - GitHub API access
  - International tech sites
- Local/domestic sites don't need proxy
- Keep proxy session brief for security
