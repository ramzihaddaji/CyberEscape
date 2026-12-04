export type GameStatus = 'IN_PROGRESS' | 'COMPLETED' | 'FAILED';
export type ChallengeProgressStatus = 'LOCKED' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED';

export interface MissionResponse {
  id: number;
  title: string;
  description: string;
  category: string;
  difficulty: string;
  orderIndex: number;
}

export interface ChallengeResponse {
  id: number;
  title: string;
  description: string;
  question: string;
  points: number;
}

export interface GameStateResponse {
  sessionCode: string;
  score: number;
  attempts: number;
  status: GameStatus;
  startedAt: string;
  completedAt: string | null;
  currentMission: MissionResponse;
  currentChallenge: ChallengeResponse;
  challengeStatus: ChallengeProgressStatus;
  attemptsUsed: number;
  maxAttempts: number;
  attemptsRemaining: number;
  hintUsed: boolean;
  hintPenalty: number;
  awardedPoints: number;
}

export interface AnswerResponse {
  correct: boolean;
  message: string;
  challengeStatus: ChallengeProgressStatus;
  attemptsUsed: number;
  maxAttempts: number;
  attemptsRemaining: number;
  pointsAwarded: number;
  totalScore: number;
  gameStatus: GameStatus;
  currentMissionId: number | null;
  currentChallengeId: number | null;
}

export interface HintResponse {
  challengeId: number;
  hint: string;
  penaltyApplied: boolean;
  penaltyPoints: number;
  totalScore: number;
  hintUsed: boolean;
}

export interface GameResultResponse {
  sessionCode: string;
  status: GameStatus;
  score: number;
  totalAttempts: number;
  completedChallenges: number;
  totalChallenges: number;
  elapsedSeconds: number;
  startedAt: string;
  completedAt: string;
}

export interface SubmitAnswerRequest {
  challengeId: number;
  answer: string;
}

export interface HintRequest {
  challengeId: number;
}

export interface MissionChallenge extends ChallengeResponse {
  mission: MissionResponse;
}
