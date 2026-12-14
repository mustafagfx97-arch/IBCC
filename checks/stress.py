import sqlite3,re,tempfile,pathlib
src=next(pathlib.Path('.').rglob('MainActivity.java')).read_text()
with tempfile.TemporaryDirectory() as d:
 path=d+'/db'
 db=sqlite3.connect(path)
 for stmt in re.findall(r'sql\("(CREATE [^"]+)"',src):
  db.execute(stmt)
 search=re.search(r'rows\("(SELECT ch,bid,c.title,.*? MATCH .*?)",q',src)[1]
 for i in range(500):
  ch=str(i)
  db.execute('insert into chapters(id,title,spec) values(?,?,?)',(ch,'Sample '+ch,'Test'))
  for j in range(100):
   key=str(j)
   text='Guillain-Barré syndrome noradrenaline' if j==3 else 'sample'
   db.execute('insert into blocks values(?,?,?,?)',(ch,key,'Synthetic',text))
   db.execute('insert into idx(docid,title,section,body) select rowid,?,?,? from blocks where ch=? and bid=?',('','',text,ch,key))
 db.commit()
 db.close()
 db=sqlite3.connect(path)
 for term in ('"guillain barre syndrome"','norepinephrine* OR noradrenaline*'):
  hits=db.execute(search,(term,)).fetchall()
  assert len(hits)==500 and all(h[1]=='3' and '⟦' in h[-1] for h in hits)
 print('500 synthetic chapters, 50000 passages, both queries passed after reopening')
