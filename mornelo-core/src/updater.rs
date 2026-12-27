use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, PartialEq, Eq)]
struct ParsedVersion {
    major: u32,
    minor: u32,
    patch: u32,
    is_prerelease: bool,
    prerelease: String,
}

fn parse_version(raw: &str) -> Option<ParsedVersion> {
    let trimmed = raw.trim().trim_start_matches(['v', 'V']);
    let (core, pre) = match trimmed.split_once('-') {
        Some((c, p)) => (c, Some(p)),
        None => (trimmed, None),
    };
    let mut parts = core.split('.');
    let major = parts.next()?.parse::<u32>().ok()?;
    let minor = parts.next().unwrap_or("0").parse::<u32>().ok()?;
    let patch = parts.next().unwrap_or("0").parse::<u32>().ok()?;
    Some(ParsedVersion {
        major,
        minor,
        patch,
        is_prerelease: pre.is_some(),
        prerelease: pre.unwrap_or("").to_string(),
    })
}

/// Returns `true` when `candidate_tag` represents a strictly newer version than `current_version`.
pub fn is_newer_version(current_version: &str, candidate_tag: &str) -> bool {
    let (Some(cur), Some(cand)) = (parse_version(current_version), parse_version(candidate_tag))
    else {
        return false;
    };
    match (cand.major, cand.minor, cand.patch).cmp(&(cur.major, cur.minor, cur.patch)) {
        std::cmp::Ordering::Greater => true,
        std::cmp::Ordering::Less => false,
        std::cmp::Ordering::Equal => match (cur.is_prerelease, cand.is_prerelease) {
            // Stable release is newer than pre-release of the same core version.
            (true, false) => true,
            (false, true) => false,
            (true, true) => cand.prerelease > cur.prerelease,
            (false, false) => false,
        },
    }
}

#[derive(Debug, Deserialize)]
struct GithubAsset {
    name: String,
    size: u64,
    browser_download_url: String,
    #[serde(default)]
    url: String,
}

#[derive(Debug, Deserialize)]
struct GithubRelease {
    tag_name: String,
    #[serde(default)]
    name: String,
    #[serde(default)]
    body: String,
    #[serde(default)]
    draft: bool,
    #[serde(default)]
    prerelease: bool,
    #[serde(default)]
    html_url: String,
    #[serde(default)]
    assets: Vec<GithubAsset>,
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct UpdateCheckResult {
    /// "update_available", "up_to_date", "no_apk", or "error"
    pub status: String,
    pub current_version: String,
    pub latest_tag: String,
    pub release_name: String,
    pub release_notes: String,
    pub is_prerelease: bool,
    pub apk_name: String,
    pub apk_url: String,
    pub apk_api_url: String,
    pub apk_size_bytes: u64,
    pub html_url: String,
    pub message: String,
}

/// Evaluates the raw JSON array returned by GitHub's `/repos/{owner}/{repo}/releases` endpoint.
pub fn evaluate_releases_json(current_version: &str, releases_json: &str) -> UpdateCheckResult {
    let base = |status: &str, msg: &str| UpdateCheckResult {
        status: status.to_string(),
        current_version: current_version.to_string(),
        latest_tag: String::new(),
        release_name: String::new(),
        release_notes: String::new(),
        is_prerelease: false,
        apk_name: String::new(),
        apk_url: String::new(),
        apk_api_url: String::new(),
        apk_size_bytes: 0,
        html_url: String::new(),
        message: msg.to_string(),
    };

    let Ok(releases) = serde_json::from_str::<Vec<GithubRelease>>(releases_json) else {
        return base("error", "Could not parse releases response.");
    };

    let mut best: Option<&GithubRelease> = None;
    for rel in releases.iter().filter(|r| !r.draft) {
        if parse_version(&rel.tag_name).is_none() {
            continue;
        }
        match best {
            None => best = Some(rel),
            Some(prev) if is_newer_version(&prev.tag_name, &rel.tag_name) => best = Some(rel),
            _ => {}
        }
    }

    let Some(latest) = best else {
        return base("up_to_date", "No published releases found yet.");
    };

    if !is_newer_version(current_version, &latest.tag_name) {
        return UpdateCheckResult {
            status: "up_to_date".to_string(),
            current_version: current_version.to_string(),
            latest_tag: latest.tag_name.clone(),
            release_name: latest.name.clone(),
            release_notes: String::new(),
            is_prerelease: latest.prerelease,
            apk_name: String::new(),
            apk_url: String::new(),
            apk_api_url: String::new(),
            apk_size_bytes: 0,
            html_url: latest.html_url.clone(),
            message: format!("You're on the latest version ({}).", latest.tag_name),
        };
    }

    let apk = latest
        .assets
        .iter()
        .find(|a| a.name.to_lowercase().ends_with(".apk"));

    match apk {
        Some(asset) => UpdateCheckResult {
            status: "update_available".to_string(),
            current_version: current_version.to_string(),
            latest_tag: latest.tag_name.clone(),
            release_name: if latest.name.trim().is_empty() {
                latest.tag_name.clone()
            } else {
                latest.name.clone()
            },
            release_notes: latest.body.clone(),
            is_prerelease: latest.prerelease,
            apk_name: asset.name.clone(),
            apk_url: asset.browser_download_url.clone(),
            apk_api_url: asset.url.clone(),
            apk_size_bytes: asset.size,
            html_url: latest.html_url.clone(),
            message: format!("Update {} is ready to install.", latest.tag_name),
        },
        None => UpdateCheckResult {
            status: "no_apk".to_string(),
            current_version: current_version.to_string(),
            latest_tag: latest.tag_name.clone(),
            release_name: latest.name.clone(),
            release_notes: latest.body.clone(),
            is_prerelease: latest.prerelease,
            apk_name: String::new(),
            apk_url: String::new(),
            apk_api_url: String::new(),
            apk_size_bytes: 0,
            html_url: latest.html_url.clone(),
            message: format!("{} is available on GitHub (no APK attached yet).", latest.tag_name),
        },
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn compares_semver_and_prerelease_tags() {
        assert!(is_newer_version("0.2.0-alpha", "v0.3.0-alpha"));
        assert!(is_newer_version("0.2.0", "v0.3.0-alpha"));
        assert!(is_newer_version("0.3.0-alpha", "v0.3.0"));
        assert!(!is_newer_version("0.3.0", "v0.3.0-alpha"));
        assert!(!is_newer_version("0.3.0-alpha", "v0.3.0-alpha"));
        assert!(!is_newer_version("0.4.0", "v0.3.9"));
    }

    #[test]
    fn picks_newest_non_draft_release_with_apk() {
        let json = r#"[
            {"tag_name":"v0.2.0-alpha","name":"Old","draft":false,"prerelease":true,"html_url":"https://example.com/2","assets":[{"name":"Mornelo-0.2.0.apk","size":100,"browser_download_url":"https://example.com/2.apk"}]},
            {"tag_name":"v0.9.0","name":"Draft","draft":true,"prerelease":false,"html_url":"","assets":[]},
            {"tag_name":"v0.3.0-alpha","name":"New","body":"Updater!","draft":false,"prerelease":true,"html_url":"https://example.com/3","assets":[{"name":"Mornelo-0.3.0.apk","size":2048,"browser_download_url":"https://example.com/3.apk"}]}
        ]"#;
        let res = evaluate_releases_json("0.2.0-alpha", json);
        assert_eq!(res.status, "update_available");
        assert_eq!(res.latest_tag, "v0.3.0-alpha");
        assert_eq!(res.apk_name, "Mornelo-0.3.0.apk");
        assert_eq!(res.apk_size_bytes, 2048);
    }

    #[test]
    fn reports_up_to_date_when_already_latest() {
        let json = r#"[
            {"tag_name":"v0.3.0-alpha","name":"Latest","draft":false,"prerelease":true,"html_url":"https://example.com/3","assets":[]}
        ]"#;
        let res = evaluate_releases_json("0.3.0-alpha", json);
        assert_eq!(res.status, "up_to_date");
    }
}
