#!/usr/bin/env python3
"""Fail Stable releases that do not descend from the latest published Stable tag."""

from __future__ import annotations

import re
import subprocess
import sys

TAG_PATTERN = re.compile(
    r"^sursargam-(\d+)\.(\d+)\.(\d+)-build-(\d+)$"
)


def git(*args: str) -> str:
    result = subprocess.run(
        ["git", *args],
        check=True,
        text=True,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
    )
    return result.stdout.strip()


def main() -> int:
    tags = git("tag", "--list", "sursargam-*-build-*").splitlines()
    stable_tags: list[tuple[tuple[int, int, int, int], str]] = []
    for tag in tags:
        match = TAG_PATTERN.fullmatch(tag)
        if match:
            stable_tags.append((tuple(map(int, match.groups())), tag))

    if not stable_tags:
        print(
            "Cannot verify Stable release lineage: no published "
            "sursargam-X.Y.Z-build-N tag is available.",
            file=sys.stderr,
        )
        return 1

    _, previous_tag = max(stable_tags)
    previous_commit = f"{previous_tag}^{{commit}}"
    try:
        git("merge-base", "--is-ancestor", previous_commit, "HEAD")
    except subprocess.CalledProcessError:
        print(
            f"Stable release lineage check failed: {previous_tag} "
            "is not an ancestor of this candidate. Rebase/merge the "
            "latest Stable source before publishing; do not build from "
            "an older or parallel baseline.",
            file=sys.stderr,
        )
        return 1

    print(
        f"Stable release lineage verified: candidate HEAD descends from "
        f"the latest published Stable release {previous_tag}."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
