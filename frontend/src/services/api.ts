import axios from 'axios';
import { ContextResponse } from '../types';

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

export const fetchContext = async (): Promise<ContextResponse> => {
  const response = await api.get<ContextResponse>('/context');
  return response.data;
};

export const generateCommitMessage = async (): Promise<string> => {
  const response = await api.post<{ message: string }>('/ai/generate-commit-message');
  return response.data.message;
};

export const summarizeProgress = async (): Promise<string> => {
  const response = await api.post<{ summary: string }>('/ai/summarize-progress');
  return response.data.summary;
};

export const suggestNextStep = async (): Promise<string> => {
  const response = await api.post<{ suggestion: string }>('/ai/suggest-next-step');
  return response.data.suggestion;
};

export interface HNStory {
  id: number;
  title: string;
  url: string;
  score: number;
  by: string;
  time: number;
}

export const fetchHackerNews = async (limit: number = 5): Promise<HNStory[]> => {
  const response = await api.get<HNStory[]>(`/hackernews?limit=${limit}`);
  return response.data;
};

