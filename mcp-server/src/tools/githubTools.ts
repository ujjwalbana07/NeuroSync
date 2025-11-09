import axios from "axios";
import { execSync } from "child_process";
import { promises as fs } from "fs";
import { join } from "path";

export interface GitHubIssue {
  number: number;
  title: string;
  state: string;
  url: string;
  body: string | null;
}

export interface CommitInfo {
  hash: string;
  message: string;
  author: string;
  date: string;
  url: string;
}

export async function getGitHubIssues(
  owner: string,
  repo: string,
  token: string
): Promise<GitHubIssue[]> {
  try {
    const response = await axios.get(
      `https://api.github.com/repos/${owner}/${repo}/issues`,
      {
        headers: {
          Authorization: `Bearer ${token}`,
          Accept: "application/vnd.github.v3+json",
        },
        params: {
          state: "open",
          per_page: 10,
        },
      }
    );

    return response.data.map((issue: any) => ({
      number: issue.number,
      title: issue.title,
      state: issue.state,
      url: issue.html_url,
      body: issue.body,
    }));
  } catch (error) {
    if (axios.isAxiosError(error)) {
      throw new Error(
        `GitHub API error: ${error.response?.status} - ${error.response?.statusText}`
      );
    }
    throw error;
  }
}

export async function getRecentCommits(
  owner: string,
  repo: string,
  branch: string,
  token: string
): Promise<CommitInfo[]> {
  try {
    const response = await axios.get(
      `https://api.github.com/repos/${owner}/${repo}/commits`,
      {
        headers: {
          Authorization: `Bearer ${token}`,
          Accept: "application/vnd.github.v3+json",
        },
        params: {
          sha: branch,
          per_page: 10,
        },
      }
    );

    return response.data.map((commit: any) => ({
      hash: commit.sha.substring(0, 7),
      message: commit.commit.message.split("\n")[0],
      author: commit.commit.author.name,
      date: commit.commit.author.date,
      url: commit.html_url,
    }));
  } catch (error) {
    if (axios.isAxiosError(error)) {
      throw new Error(
        `GitHub API error: ${error.response?.status} - ${error.response?.statusText}`
      );
    }
    throw error;
  }
}

export async function readActiveBranch(repoPath: string): Promise<string> {
  try {
    const branch = execSync("git rev-parse --abbrev-ref HEAD", {
      cwd: repoPath,
      encoding: "utf-8",
    }).trim();
    return branch;
  } catch (error) {
    throw new Error(
      `Failed to read active branch from ${repoPath}: ${error instanceof Error ? error.message : String(error)}`
    );
  }
}

export async function writeToFile(filepath: string, text: string): Promise<void> {
  try {
    const fullPath = join(process.cwd(), filepath);
    await fs.writeFile(fullPath, text, "utf-8");
  } catch (error) {
    throw new Error(
      `Failed to write file ${filepath}: ${error instanceof Error ? error.message : String(error)}`
    );
  }
}

