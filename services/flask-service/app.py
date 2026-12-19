from flask import Flask, jsonify, request
import requests, os
app=Flask(__name__)
NODE=os.getenv('NODE_API_URL','http://localhost:3000')
INTERNAL_SERVICE_SECRET=os.getenv('INTERNAL_SERVICE_SECRET','development-internal-service-secret')
INTERNAL_HEADERS={'X-Internal-Service-Key':INTERNAL_SERVICE_SECRET}
ATTENDANCE_SUBJECTS={'Computer Science','Engineering','Business'}
def node_get(path):
    r=requests.get(NODE+path,timeout=5); r.raise_for_status(); return r.json()
def node_post(path,payload):
    r=requests.post(NODE+path,json=payload,headers=INTERNAL_HEADERS,timeout=5); r.raise_for_status(); return r.json()
@app.get('/api/health')
def health(): return jsonify(status='ok',service='flask-service')
@app.get('/api/attendance')
def attendance_with_edits():
    try:
        return jsonify(node_get('/api/shared/attendance'))
    except requests.RequestException:
        return jsonify(error='Node API unavailable'),503
@app.get('/api/attendance/<student_id>')
def student_attendance(student_id):
    records=node_get('/api/shared/attendance')
    matches=[r for r in records if r.get('studentId')==student_id]
    if not matches:return jsonify(error='Attendance not found'),404
    return jsonify(matches)
@app.post('/api/attendance')
def mark_attendance_cache():
    b=request.get_json(silent=True) or {}
    missing=[k for k in ('studentId','subject','totalClasses','presentClasses') if k not in b]
    if missing:return jsonify(error='Missing fields',fields=missing),400
    try:
        total=int(b['totalClasses']);present=int(b['presentClasses'])
        if total<=0 or present<0 or present>total:return jsonify(error='Invalid attendance values'),400
    except (TypeError,ValueError):return jsonify(error='Attendance values must be numbers'),400
    if b.get('subject') and b.get('subject') not in ATTENDANCE_SUBJECTS:return jsonify(error='Subject must be Computer Science, Engineering, or Business'),400
    record={**b,'totalClasses':total,'presentClasses':present,'percentage':round(present/total*100)}
    try:
        return jsonify(node_post('/api/shared/attendance',record)),201
    except requests.RequestException:
        return jsonify(error='Could not persist attendance'),503
@app.get('/api/attendance/report/<student_id>')
def attendance_report(student_id):
    records=node_get('/api/shared/attendance')
    matches=[r for r in records if r.get('studentId')==student_id]
    if not matches:return jsonify(error='Attendance not found'),404
    total=sum(int(r.get('totalClasses',0)) for r in matches)
    present=sum(int(r.get('presentClasses',0)) for r in matches)
    percentage=round(present/total*100) if total>0 else 0
    return jsonify(studentId=student_id,percentage=percentage,status='Good standing' if percentage>=75 else 'Needs improvement')
@app.get('/api/results')
def results():
    try:return jsonify(node_get('/api/shared/results'))
    except requests.RequestException:return jsonify(error='Node API unavailable'),503
@app.get('/api/results/<student_id>')
def student_results(student_id):
    r=[x for x in node_get('/api/shared/results') if x['studentId']==student_id]
    if not r:return jsonify(error='Results not found'),404
    return jsonify(r)
@app.post('/api/results')
def submit_results():
    b=request.get_json(silent=True) or {}
    missing=[k for k in ('studentId','subject','marks') if k not in b]
    if missing:return jsonify(error='Missing fields',fields=missing),400
    try:marks=float(b['marks'])
    except (TypeError,ValueError):return jsonify(error='Marks must be numeric',fields=missing),400
    if marks<0 or marks>100:return jsonify(error='Marks must be between 0 and 100'),400
    grade='A+' if marks>=90 else 'A' if marks>=80 else 'B' if marks>=70 else 'C' if marks>=60 else 'D' if marks>=50 else 'F'
    record={**b,'marks':marks,'grade':grade}
    try:return jsonify(node_post('/api/shared/results',record)),201
    except requests.RequestException:return jsonify(error='Could not persist result'),503
@app.put('/api/attendance/<record_id>')
def update_attendance(record_id):
    b=request.get_json(silent=True) or {}
    try:
        r=requests.put(NODE+'/api/shared/attendance/'+record_id,json=b,timeout=5,headers=INTERNAL_HEADERS)
        r.raise_for_status()
        return jsonify(r.json())
    except requests.HTTPError:
        try:return jsonify(r.json()),r.status_code
        except Exception:return jsonify(error='Could not update attendance'),r.status_code
    except requests.RequestException:
        return jsonify(error='Could not update attendance'),503
@app.delete('/api/attendance/<record_id>')
def delete_attendance(record_id):
    try:
        r=requests.delete(NODE+'/api/shared/attendance/'+record_id,timeout=5,headers=INTERNAL_HEADERS)
        r.raise_for_status()
        return '',204
    except requests.RequestException:
        return jsonify(error='Could not delete attendance'),503
@app.put('/api/results/<record_id>')
def update_result(record_id):
    b=request.get_json(silent=True) or {}
    try:
        marks=float(b.get('marks',0)); grade='A+' if marks>=90 else 'A' if marks>=80 else 'B' if marks>=70 else 'C' if marks>=60 else 'D' if marks>=50 else 'F'
        b={**b,'grade':grade}
        r=requests.put(NODE+'/api/shared/results/'+record_id,json=b,timeout=5,headers=INTERNAL_HEADERS); r.raise_for_status(); return jsonify(r.json())
    except (TypeError,ValueError):return jsonify(error='Marks must be numeric'),400
    except requests.RequestException:return jsonify(error='Could not update result'),503
@app.delete('/api/results/<record_id>')
def delete_result(record_id):
    try:
        r=requests.delete(NODE+'/api/shared/results/'+record_id,timeout=5,headers=INTERNAL_HEADERS); r.raise_for_status(); return '',204
    except requests.RequestException:return jsonify(error='Could not delete result'),503
@app.errorhandler(404)
def not_found(e):return jsonify(error='Endpoint not found'),404
@app.errorhandler(500)
def server_error(e):return jsonify(error='Internal server error'),500
if __name__=='__main__':app.run(host='0.0.0.0',port=5000)