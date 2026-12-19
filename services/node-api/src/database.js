const Database=require('better-sqlite3');
const fs=require('fs');
const path=require('path');

const dbPath=process.env.DATABASE_FILE||path.resolve(__dirname,'../../../data/college.db');
const legacyPath=process.env.DATA_FILE||path.resolve(__dirname,'../../../data/college.json');

fs.mkdirSync(path.dirname(dbPath),{recursive:true});
const db=new Database(dbPath);
db.pragma('journal_mode=WAL');
db.exec('CREATE TABLE IF NOT EXISTS data_sections (name TEXT PRIMARY KEY, value TEXT NOT NULL)');

function migrateLegacyData(){
  if(!fs.existsSync(legacyPath))return;
  const seed=JSON.parse(fs.readFileSync(legacyPath,'utf8'));
  const insert=db.prepare('INSERT OR IGNORE INTO data_sections(name,value) VALUES (?,?)');
  const migrate=db.transaction(()=>Object.entries(seed).forEach(([name,value])=>insert.run(name,JSON.stringify(value))));
  migrate();
}

migrateLegacyData();

function readData(){
  const rows=db.prepare('SELECT name,value FROM data_sections').all();
  return rows.reduce((data,row)=>{data[row.name]=JSON.parse(row.value);return data;},{});
}

function writeData(data){
  const upsert=db.prepare('INSERT INTO data_sections(name,value) VALUES (?,?) ON CONFLICT(name) DO UPDATE SET value=excluded.value');
  const save=db.transaction(()=>Object.entries(data).forEach(([name,value])=>upsert.run(name,JSON.stringify(value))));
  save();
}

function close(){db.close();}
module.exports={readData,writeData,close};
