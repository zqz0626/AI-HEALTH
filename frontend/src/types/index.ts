// 用户相关类型
export interface User {
  id: number;
  username: string;
  password: string;
  email: string;
  phone: string;
  createdAt: string;
  updatedAt: string;
  avatar?: string;
  photos?: string[];
}

// 食物记录相关类型
export interface FoodItem {
  id?: number;
  foodName: string;
  calories: number;
  quantity: number;
  unit: string;
}

export interface FoodRecord {
  id?: number;
  recordName: string;
  recordTime: string;
  notes?: string;
  username: string;
  foodItems: FoodItem[];
  photos?: Array<{
    file?: File;
    preview?: string;
  }>;
  favorited?: boolean;
}

// 运动记录相关类型
export interface ExerciseItem {
  id?: number;
  exerciseName: string;
  duration: number;
  caloriesBurned: number;
}

export interface ExerciseRecord {
  id?: number;
  recordName: string;
  recordTime: string;
  caloriesBurned: number;
  notes?: string;
  username: string;
  exerciseItems: ExerciseItem[];
  photos?: Array<{
    file?: File;
    preview?: string;
  }>;
  favorited?: boolean;
}

// 睡眠记录相关类型
export interface SleepRecord {
  id?: number;
  recordName: string;
  sleepTime: string;
  wakeTime: string;
  duration: number;
  sleepQuality: string;
  notes?: string;
  username: string;
  photos?: Array<{
    file?: File;
    preview?: string;
  }>;
  favorited?: boolean;
}

// 体重记录相关类型
export interface WeightRecord {
  id?: number;
  weight: number;
  recordDate: string;
  notes?: string;
  username: string;
  favorited?: boolean;
}

// 情绪记录相关类型
export interface MoodRecord {
  id?: number;
  mood: string;
  recordTime: string;
  notes?: string;
  username: string;
  photos?: Array<{
    file?: File;
    preview?: string;
  }>;
  favorited?: boolean;
}

// API响应类型
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data?: T;
  error?: string;
}

// 登录请求类型
export interface LoginRequest {
  username: string;
  password: string;
  captcha: string;
}

// 注册请求类型
export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
  phone: string;
}

// 主题相关类型
export interface ThemeState {
  isDark: boolean;
  theme: string;
}

// 健康数据摘要类型
export interface HealthSummary {
  totalCalories?: number;
  totalExerciseTime?: number;
  averageSleepDuration?: number;
  weightTrend?: number[];
  moodDistribution?: Record<string, number>;
}
