import { useEffect, useState } from 'react';
import { ROLES, RoleContext } from './roleUtils';

const ROLE_STORAGE_KEY = 'codejudge_dev_role';
const STUDENT_NAME_STORAGE_KEY = 'codejudge_student_name';

export function RoleProvider({ children }) {
  const [role, setRole] = useState(() => {
    try {
      const saved = window.localStorage.getItem(ROLE_STORAGE_KEY);
      return saved === ROLES.INSTRUCTOR ? ROLES.INSTRUCTOR : ROLES.STUDENT;
    } catch {
      return ROLES.STUDENT;
    }
  });

  const [studentName, setStudentName] = useState(() => {
    try {
      return window.localStorage.getItem(STUDENT_NAME_STORAGE_KEY) || 'Alice';
    } catch {
      return 'Alice';
    }
  });

  useEffect(() => {
    try {
      window.localStorage.setItem(ROLE_STORAGE_KEY, role);
    } catch {
      // Ignore storage errors in restricted contexts
    }
  }, [role]);

  useEffect(() => {
    try {
      window.localStorage.setItem(STUDENT_NAME_STORAGE_KEY, studentName);
    } catch {
      // Ignore storage errors in restricted contexts
    }
  }, [studentName]);

  return (
    <RoleContext.Provider value={{ role, setRole, studentName, setStudentName }}>
      {children}
    </RoleContext.Provider>
  );
}
