export const MOCK_PROBLEMS = [
  {
    id: 1,
    title: 'Target Sum Indices',
    difficulty: 'EASY',
    timeLimitMs: 2000,
    memoryLimitMb: 256,
  },
  {
    id: 2,
    title: 'Sum of Two Integers',
    difficulty: 'EASY',
    timeLimitMs: 2000,
    memoryLimitMb: 256,
  },
  {
    id: 3,
    title: 'Valid Parentheses',
    difficulty: 'EASY',
    timeLimitMs: 1500,
    memoryLimitMb: 256,
  },
  {
    id: 4,
    title: 'Maximum Subarray Sum',
    difficulty: 'MEDIUM',
    timeLimitMs: 2000,
    memoryLimitMb: 256,
  },
  {
    id: 5,
    title: 'Merge Overlapping Intervals',
    difficulty: 'MEDIUM',
    timeLimitMs: 2500,
    memoryLimitMb: 256,
  },
  {
    id: 6,
    title: 'Shortest Path in Weighted Grid',
    difficulty: 'HARD',
    timeLimitMs: 3000,
    memoryLimitMb: 512,
  },
  {
    id: 7,
    title: 'Longest Increasing Subsequence',
    difficulty: 'MEDIUM',
    timeLimitMs: 2000,
    memoryLimitMb: 256,
  },
  {
    id: 8,
    title: 'Word Ladder Transformation',
    difficulty: 'HARD',
    timeLimitMs: 3000,
    memoryLimitMb: 512,
  },
];

export const MOCK_PROBLEM_DETAILS = {
  1: {
    id: 1,
    title: 'Target Sum Indices',
    description:
      'Given an integer array and a target integer value, find two distinct zero-based indices whose elements sum up to the target.\n\nInput Format:\n- First line: integer n (2 <= n <= 10^4), the length of the array.\n- Second line: n space-separated integers.\n- Third line: integer target.\n\nOutput Format:\n- Print the two zero-based indices separated by a single space.',
    difficulty: 'EASY',
    timeLimitMs: 2000,
    memoryLimitMb: 256,
    sampleTestCases: [
      {
        id: 1,
        input: '4\n2 7 11 15\n9',
        expectedOutput: '0 1',
      },
      {
        id: 2,
        input: '3\n3 2 4\n6',
        expectedOutput: '1 2',
      },
    ],
  },
  2: {
    id: 2,
    title: 'Sum of Two Integers',
    description:
      'Read two integers a and b from standard input and output their sum.\n\nConstraints:\n- -10^9 <= a, b <= 10^9\n- Use 64-bit integers if intermediate overflow is possible.',
    difficulty: 'EASY',
    timeLimitMs: 2000,
    memoryLimitMb: 256,
    sampleTestCases: [
      {
        id: 3,
        input: '3 5',
        expectedOutput: '8',
      },
      {
        id: 4,
        input: '-12 20',
        expectedOutput: '8',
      },
    ],
  },
  3: {
    id: 3,
    title: 'Valid Parentheses',
    description:
      'Given a string s containing only the characters "(", ")", "{", "}", "[", and "]", determine if the input string is valid.\n\nA string is valid if:\n1. Open brackets are closed by the same type of brackets.\n2. Open brackets are closed in the correct order.\n\nOutput "true" if valid, otherwise "false".\n\nConstraints:\n- 1 <= s.length <= 10^4',
    difficulty: 'EASY',
    timeLimitMs: 1500,
    memoryLimitMb: 256,
    sampleTestCases: [
      {
        id: 5,
        input: '({[]})',
        expectedOutput: 'true',
      },
      {
        id: 6,
        input: '([)]',
        expectedOutput: 'false',
      },
    ],
  },
  4: {
    id: 4,
    title: 'Maximum Subarray Sum',
    description:
      'Given an integer array nums of size n, find the contiguous subarray (containing at least one number) which has the largest sum and print its sum.\n\nConstraints:\n- 1 <= n <= 10^5\n- -10^4 <= nums[i] <= 10^4',
    difficulty: 'MEDIUM',
    timeLimitMs: 2000,
    memoryLimitMb: 256,
    sampleTestCases: [
      {
        id: 7,
        input: '9\n-2 1 -3 4 -1 2 1 -5 4',
        expectedOutput: '6',
      },
    ],
  },
  5: {
    id: 5,
    title: 'Merge Overlapping Intervals',
    description:
      'Given n intervals [start, end], merge all overlapping intervals and print the resulting non-overlapping intervals sorted by start time.\n\nConstraints:\n- 1 <= n <= 10^4\n- 0 <= start <= end <= 10^6',
    difficulty: 'MEDIUM',
    timeLimitMs: 2500,
    memoryLimitMb: 256,
    sampleTestCases: [
      {
        id: 8,
        input: '4\n1 3\n2 6\n8 10\n15 18',
        expectedOutput: '1 6\n8 10\n15 18',
      },
    ],
  },
  6: {
    id: 6,
    title: 'Shortest Path in Weighted Grid',
    description:
      'Given an R x C grid of non-negative movement costs, find the minimum total cost to travel from top-left (0, 0) to bottom-right (R - 1, C - 1) moving up, down, left, or right.\n\nConstraints:\n- 1 <= R, C <= 500\n- 0 <= grid[r][c] <= 10^4',
    difficulty: 'HARD',
    timeLimitMs: 3000,
    memoryLimitMb: 512,
    sampleTestCases: [
      {
        id: 9,
        input: '3 3\n1 3 1\n1 5 1\n4 2 1',
        expectedOutput: '7',
      },
    ],
  },
  7: {
    id: 7,
    title: 'Longest Increasing Subsequence',
    description:
      'Given an integer array nums of length n, compute the length of the longest strictly increasing subsequence.\n\nConstraints:\n- 1 <= n <= 10^5\n- -10^9 <= nums[i] <= 10^9',
    difficulty: 'MEDIUM',
    timeLimitMs: 2000,
    memoryLimitMb: 256,
    sampleTestCases: [
      {
        id: 10,
        input: '8\n10 9 2 5 3 7 101 18',
        expectedOutput: '4',
      },
    ],
  },
  8: {
    id: 8,
    title: 'Word Ladder Transformation',
    description:
      'Given beginWord, endWord, and a dictionary of words, find the length of the shortest transformation sequence from beginWord to endWord changing one letter at a time.\n\nConstraints:\n- 1 <= word length <= 10\n- 1 <= dictionary size <= 5000',
    difficulty: 'HARD',
    timeLimitMs: 3000,
    memoryLimitMb: 512,
    sampleTestCases: [
      {
        id: 11,
        input: 'hit cog\n6\nhot dot dog lot log cog',
        expectedOutput: '5',
      },
    ],
  },
};

export function getMockProblemDetail(id) {
  const numericId = Number(id);
  return MOCK_PROBLEM_DETAILS[numericId] || null;
}
