import { useQuery } from '@tanstack/react-query';
import { fetchContext, generateCommitMessage, summarizeProgress, suggestNextStep, fetchHackerNews } from '../services/api';
import { GitBranch, GitCommit, AlertCircle, Loader2, Sparkles, FileText, Lightbulb, CheckSquare, Newspaper } from 'lucide-react';
import { useState } from 'react';

export default function Dashboard() {
  const [aiResponse, setAiResponse] = useState<string>('');
  const [isLoading, setIsLoading] = useState(false);

  const { data: context, isLoading: contextLoading, error } = useQuery({
    queryKey: ['context'],
    queryFn: fetchContext,
    refetchInterval: 30000, // Refetch every 30 seconds
  });

  const { data: hackerNews } = useQuery({
    queryKey: ['hackernews'],
    queryFn: () => fetchHackerNews(5),
    refetchInterval: 300000, // Refetch every 5 minutes
  });

  const handleAction = async (action: () => Promise<string>, label: string) => {
    setIsLoading(true);
    setAiResponse('');
    try {
      const result = await action();
      setAiResponse(result);
    } catch (err) {
      setAiResponse(`Error: ${err instanceof Error ? err.message : 'Unknown error'}`);
    } finally {
      setIsLoading(false);
    }
  };

  if (contextLoading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <Loader2 className="w-8 h-8 animate-spin text-blue-500" />
      </div>
    );
  }

  if (error) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="text-red-500">Error loading context</div>
      </div>
    );
  }

  return (
    <div className="container mx-auto px-4 py-8 max-w-7xl">
      <header className="mb-8">
        <h1 className="text-4xl font-bold text-white mb-2">🧠 NeuroSync</h1>
        <p className="text-gray-400">Developer Productivity AI Dashboard</p>
      </header>

      {/* Active Branch */}
      <div className="bg-gray-800 rounded-lg p-6 mb-6 shadow-lg">
        <div className="flex items-center gap-3 mb-4">
          <GitBranch className="w-6 h-6 text-blue-400" />
          <h2 className="text-xl font-semibold text-white">Active Branch</h2>
        </div>
        <p className="text-2xl font-mono text-blue-300">{context?.activeBranch || 'main'}</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
        {/* Open Issues */}
        <div className="bg-gray-800 rounded-lg p-6 shadow-lg">
          <div className="flex items-center gap-3 mb-4">
            <AlertCircle className="w-6 h-6 text-yellow-400" />
            <h2 className="text-xl font-semibold text-white">Open Issues</h2>
            <span className="ml-auto bg-yellow-500/20 text-yellow-400 px-3 py-1 rounded-full text-sm">
              {context?.openIssues.length || 0}
            </span>
          </div>
          <div className="space-y-3 max-h-64 overflow-y-auto">
            {context?.openIssues.length ? (
              context.openIssues.map((issue) => (
                <a
                  key={issue.number}
                  href={issue.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="block p-3 bg-gray-700/50 rounded hover:bg-gray-700 transition-colors"
                >
                  <div className="flex items-start gap-2">
                    <span className="text-blue-400 font-semibold">#{issue.number}</span>
                    <span className="text-white flex-1">{issue.title}</span>
                  </div>
                </a>
              ))
            ) : (
              <p className="text-gray-500">No open issues</p>
            )}
          </div>
        </div>

        {/* Recent Commits */}
        <div className="bg-gray-800 rounded-lg p-6 shadow-lg">
          <div className="flex items-center gap-3 mb-4">
            <GitCommit className="w-6 h-6 text-green-400" />
            <h2 className="text-xl font-semibold text-white">Recent Commits</h2>
          </div>
          <div className="space-y-3 max-h-64 overflow-y-auto">
            {context?.recentCommits.length ? (
              context.recentCommits.map((commit) => (
                <a
                  key={commit.hash}
                  href={commit.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="block p-3 bg-gray-700/50 rounded hover:bg-gray-700 transition-colors"
                >
                  <div className="flex items-start gap-2 mb-1">
                    <span className="text-green-400 font-mono text-sm">{commit.hash}</span>
                    <span className="text-white flex-1 text-sm">{commit.message}</span>
                  </div>
                  <div className="text-xs text-gray-500">
                    {commit.author} • {new Date(commit.date).toLocaleDateString()}
                  </div>
                </a>
              ))
            ) : (
              <p className="text-gray-500">No recent commits</p>
            )}
          </div>
        </div>
      </div>

      {/* TODOs */}
      {context?.todos && context.todos.length > 0 && (
        <div className="bg-gray-800 rounded-lg p-6 shadow-lg mb-6">
          <div className="flex items-center gap-3 mb-4">
            <CheckSquare className="w-6 h-6 text-orange-400" />
            <h2 className="text-xl font-semibold text-white">TODOs in Code</h2>
            <span className="ml-auto bg-orange-500/20 text-orange-400 px-3 py-1 rounded-full text-sm">
              {context.todos.length}
            </span>
          </div>
          <div className="space-y-2 max-h-64 overflow-y-auto">
            {context.todos.map((todo, index) => (
              <div
                key={index}
                className="p-3 bg-gray-700/50 rounded text-sm"
              >
                <p className="text-gray-300">{todo}</p>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Hacker News */}
      {hackerNews && hackerNews.length > 0 && (
        <div className="bg-gray-800 rounded-lg p-6 shadow-lg mb-6">
          <div className="flex items-center gap-3 mb-4">
            <Newspaper className="w-6 h-6 text-red-400" />
            <h2 className="text-xl font-semibold text-white">Top Hacker News</h2>
          </div>
          <div className="space-y-3 max-h-64 overflow-y-auto">
            {hackerNews.map((story) => (
              <a
                key={story.id}
                href={story.url || `https://news.ycombinator.com/item?id=${story.id}`}
                target="_blank"
                rel="noopener noreferrer"
                className="block p-3 bg-gray-700/50 rounded hover:bg-gray-700 transition-colors"
              >
                <div className="flex items-start justify-between gap-2">
                  <span className="text-white flex-1">{story.title}</span>
                  <span className="text-red-400 text-xs whitespace-nowrap ml-2">
                    {story.score} pts
                  </span>
                </div>
                <div className="text-xs text-gray-500 mt-1">
                  by {story.by}
                </div>
              </a>
            ))}
          </div>
        </div>
      )}

      {/* AI Actions */}
      <div className="bg-gray-800 rounded-lg p-6 shadow-lg mb-6">
        <h2 className="text-xl font-semibold text-white mb-4 flex items-center gap-2">
          <Sparkles className="w-6 h-6 text-purple-400" />
          AI Actions
        </h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <button
            onClick={() => handleAction(generateCommitMessage, 'Generate Commit Message')}
            disabled={isLoading}
            className="flex items-center justify-center gap-2 px-4 py-3 bg-blue-600 hover:bg-blue-700 disabled:bg-gray-600 disabled:cursor-not-allowed text-white rounded-lg transition-colors"
          >
            <FileText className="w-5 h-5" />
            Generate Commit Message
          </button>
          <button
            onClick={() => handleAction(summarizeProgress, 'Summarize Progress')}
            disabled={isLoading}
            className="flex items-center justify-center gap-2 px-4 py-3 bg-green-600 hover:bg-green-700 disabled:bg-gray-600 disabled:cursor-not-allowed text-white rounded-lg transition-colors"
          >
            <FileText className="w-5 h-5" />
            Summarize Progress
          </button>
          <button
            onClick={() => handleAction(suggestNextStep, 'Suggest Next Step')}
            disabled={isLoading}
            className="flex items-center justify-center gap-2 px-4 py-3 bg-purple-600 hover:bg-purple-700 disabled:bg-gray-600 disabled:cursor-not-allowed text-white rounded-lg transition-colors"
          >
            <Lightbulb className="w-5 h-5" />
            Suggest Next Step
          </button>
        </div>
      </div>

      {/* AI Response */}
      {aiResponse && (
        <div className="bg-gray-800 rounded-lg p-6 shadow-lg">
          <h2 className="text-xl font-semibold text-white mb-4 flex items-center gap-2">
            <Sparkles className="w-6 h-6 text-purple-400" />
            AI Response
          </h2>
          <div className="bg-gray-900/50 rounded p-4">
            <p className="text-gray-300 whitespace-pre-wrap">{aiResponse}</p>
          </div>
        </div>
      )}

      {isLoading && (
        <div className="flex items-center justify-center py-8">
          <Loader2 className="w-8 h-8 animate-spin text-purple-500" />
        </div>
      )}
    </div>
  );
}

