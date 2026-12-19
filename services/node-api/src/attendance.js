function attendancePercentage(presentClasses,totalClasses){
  const present=Number(presentClasses),total=Number(totalClasses);
  if(!Number.isFinite(present)||!Number.isFinite(total)||total<=0||present<0||present>total)return 0;
  return Math.round(present/total*100);
}
module.exports={attendancePercentage};
