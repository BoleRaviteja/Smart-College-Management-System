export function canAccessRole(role,path){
  const adminRoutes=['/dashboard','/students','/faculty','/courses','/attendance','/results','/placements'];
  const facultyRoutes=['/dashboard','/attendance','/results'];
  const studentRoutes=['/dashboard'];
  if(role==='admin')return adminRoutes.includes(path);
  if(role==='faculty')return facultyRoutes.includes(path);
  if(role==='student')return studentRoutes.includes(path);
  return false;
}
