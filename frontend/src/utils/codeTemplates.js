export const SUPPORTED_LANGUAGES = [
  {
    id: 'JAVA',
    label: 'Java 21',
    monacoLanguage: 'java',
    filename: 'Main.java',
  },
  {
    id: 'C',
    label: 'C (GCC)',
    monacoLanguage: 'c',
    filename: 'main.c',
  },
  {
    id: 'PYTHON',
    label: 'Python 3',
    monacoLanguage: 'python',
    filename: 'main.py',
  },
];

export const CODE_TEMPLATES = {
  JAVA: `import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        // Read from standard input and print result to standard output
        sc.close();
    }
}
`,
  C: `#include <stdio.h>

int main(void) {
    /* Read from stdin and print result to stdout */
    return 0;
}
`,
  PYTHON: `import sys

def solve():
    data = sys.stdin.read().split()
    # Read from standard input and print result to standard output

if __name__ == "__main__":
    solve()
`,
};

export function getLanguageConfig(languageId) {
  return (
    SUPPORTED_LANGUAGES.find((lang) => lang.id === languageId) ||
    SUPPORTED_LANGUAGES[0]
  );
}
