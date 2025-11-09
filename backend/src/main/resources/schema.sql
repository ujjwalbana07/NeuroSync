-- NeuroSync Developer Context Schema

CREATE TABLE IF NOT EXISTS developer_context (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    issue_number INTEGER,
    commit_hash VARCHAR(40),
    branch VARCHAR(255),
    summary TEXT,
    metadata JSONB
);

CREATE INDEX IF NOT EXISTS idx_developer_context_branch ON developer_context(branch);
CREATE INDEX IF NOT EXISTS idx_developer_context_issue ON developer_context(issue_number);
CREATE INDEX IF NOT EXISTS idx_developer_context_timestamp ON developer_context(timestamp DESC);

