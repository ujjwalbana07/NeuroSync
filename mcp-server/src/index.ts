#!/usr/bin/env node

import { Server } from "@modelcontextprotocol/sdk/server/index.js";
import { StdioServerTransport } from "@modelcontextprotocol/sdk/server/stdio.js";
import {
  CallToolRequestSchema,
  ListToolsRequestSchema,
  Tool,
} from "@modelcontextprotocol/sdk/types.js";
import { getGitHubIssues, getRecentCommits, readActiveBranch, writeToFile } from "./tools/githubTools.js";
import dotenv from "dotenv";

dotenv.config();

const GITHUB_TOKEN = process.env.GITHUB_TOKEN || "";

class NeuroSyncMCPServer {
  private server: Server;

  constructor() {
    this.server = new Server(
      {
        name: "neurosync-mcp-server",
        version: "1.0.0",
      },
      {
        capabilities: {
          tools: {},
        },
      }
    );

    this.setupToolHandlers();
    this.setupErrorHandling();
  }

  private setupToolHandlers() {
    this.server.setRequestHandler(ListToolsRequestSchema, async () => ({
      tools: [
        {
          name: "getGitHubIssues",
          description: "Fetch open issues from a GitHub repository",
          inputSchema: {
            type: "object",
            properties: {
              owner: {
                type: "string",
                description: "Repository owner (e.g., 'octocat')",
              },
              repo: {
                type: "string",
                description: "Repository name (e.g., 'Hello-World')",
              },
            },
            required: ["owner", "repo"],
          },
        },
        {
          name: "getRecentCommits",
          description: "Fetch recent commits from a GitHub repository branch",
          inputSchema: {
            type: "object",
            properties: {
              owner: {
                type: "string",
                description: "Repository owner",
              },
              repo: {
                type: "string",
                description: "Repository name",
              },
              branch: {
                type: "string",
                description: "Branch name (default: 'main')",
                default: "main",
              },
            },
            required: ["owner", "repo"],
          },
        },
        {
          name: "readActiveBranch",
          description: "Read the active branch from a local repository path",
          inputSchema: {
            type: "object",
            properties: {
              repoPath: {
                type: "string",
                description: "Path to the local repository",
              },
            },
            required: ["repoPath"],
          },
        },
        {
          name: "writeToFile",
          description: "Write text content to a file",
          inputSchema: {
            type: "object",
            properties: {
              filepath: {
                type: "string",
                description: "Path to the file to write",
              },
              text: {
                type: "string",
                description: "Content to write to the file",
              },
            },
            required: ["filepath", "text"],
          },
        },
      ] as Tool[],
    }));

    this.server.setRequestHandler(CallToolRequestSchema, async (request) => {
      const { name, arguments: args } = request.params;

      try {
        switch (name) {
          case "getGitHubIssues": {
            const issues = await getGitHubIssues(
              args?.owner as string,
              args?.repo as string,
              GITHUB_TOKEN
            );
            return {
              content: [
                {
                  type: "text",
                  text: JSON.stringify(issues, null, 2),
                },
              ],
            };
          }

          case "getRecentCommits": {
            const commits = await getRecentCommits(
              args?.owner as string,
              args?.repo as string,
              args?.branch as string || "main",
              GITHUB_TOKEN
            );
            return {
              content: [
                {
                  type: "text",
                  text: JSON.stringify(commits, null, 2),
                },
              ],
            };
          }

          case "readActiveBranch": {
            const branch = await readActiveBranch(args?.repoPath as string);
            return {
              content: [
                {
                  type: "text",
                  text: JSON.stringify({ branch }, null, 2),
                },
              ],
            };
          }

          case "writeToFile": {
            await writeToFile(args?.filepath as string, args?.text as string);
            return {
              content: [
                {
                  type: "text",
                  text: JSON.stringify({ 
                    success: true, 
                    filepath: args?.filepath,
                    message: "File written successfully" 
                  }, null, 2),
                },
              ],
            };
          }

          default:
            throw new Error(`Unknown tool: ${name}`);
        }
      } catch (error) {
        const errorMessage = error instanceof Error ? error.message : String(error);
        return {
          content: [
            {
              type: "text",
              text: JSON.stringify({ error: errorMessage }, null, 2),
            },
          ],
          isError: true,
        };
      }
    });
  }

  private setupErrorHandling() {
    this.server.onerror = (error) => {
      console.error("[MCP Error]", error);
    };

    process.on("SIGINT", async () => {
      await this.server.close();
      process.exit(0);
    });
  }

  async run() {
    const transport = new StdioServerTransport();
    await this.server.connect(transport);
    console.error("NeuroSync MCP Server running on stdio");
  }
}

const server = new NeuroSyncMCPServer();
server.run().catch(console.error);

