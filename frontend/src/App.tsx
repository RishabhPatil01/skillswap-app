import { useCallback, useEffect, useState } from 'react';
import HoloScene, { SECTIONS, type SectionId } from './components/HoloScene';
import { api, post, token } from './api';

type Any = Record<string, any>;

export default function App() {
  const [user, setUser] = useState<Any | null>(null);
  const [dash, setDash] = useState<Any | null>(null);
  const [skills, setSkills] = useState<Any[]>([]);
  const [convs, setConvs] = useState<Any[]>([]);
  const [msgs, setMsgs] = useState<Any[]>([]);
  const [activeConv, setActiveConv] = useState<number | null>(null);
  const [selected, setSelected] = useState<SectionId>('dashboard');
  const [open, setOpen] = useState<SectionId | null>(null);
  const [err, setErr] = useState('');
  const [notice, setNotice] = useState('');
  const [theme, setTheme] = useState(localStorage.getItem('ss_theme') ?? 'dark');
  const [form, setForm] = useState<Any>({});

  useEffect(() => { document.documentElement.dataset.theme = theme; localStorage.setItem('ss_theme', theme); }, [theme]);

  const refresh = useCallback(async () => {
    if (!token()) return;
    try {
      const [me, d, sk, cv] = await Promise.all([
        api('/api/me'), api('/api/dashboard'), api('/api/skills'), api('/api/conversations')]);
      setUser(me); setDash(d); setSkills(sk); setConvs(cv);
    } catch { localStorage.removeItem('ss_token'); setUser(null); }
  }, []);
  useEffect(() => { refresh(); }, [refresh]);

  const run = async (fn: () => Promise<any>, ok?: string) => {
    setErr(''); try { const r = await fn(); if (ok) setNotice(ok); await refresh(); return r; }
    catch (e: any) { setErr(e.message); }
  };
  const f = (k: string) => (e: any) => setForm({ ...form, [k]: e.target.value });

  if (!user) return (
    <main className="auth">
      <div style={{ textAlign: 'right' }}><button className="ghost" aria-label="Toggle theme" onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}>{theme === 'dark' ? '☀️ Light' : '🌙 Dark'}</button></div>
      <h1>Skill<span>Swap</span></h1><p className="tag">Learn. Teach. Exchange.</p>
      {err && <p className="err">{err}</p>}{notice && <p className="ok">{notice}</p>}
      <form onSubmit={(e) => { e.preventDefault(); run(async () => {
        const r = await post('/api/auth/login', { email: form.email, password: form.password });
        localStorage.setItem('ss_token', r.token); setUser(r.user);
      }); }}>
        <input placeholder="Email" type="email" required onChange={f('email')} />
        <input placeholder="Password" type="password" required onChange={f('password')} />
        <button>Log in</button>
      </form>
      <details><summary>New student? Register</summary>
        <form onSubmit={(e) => { e.preventDefault(); run(async () => {
          const r = await post('/api/auth/register', { fullName: form.fullName, email: form.email, password: form.password });
          if (r.devVerificationToken) { await post('/api/auth/verify-email', { token: r.devVerificationToken });
            setNotice('Registered and email verified (dev mail mode). Now log in.'); }
          else setNotice(r.message);
        }); }}>
          <input placeholder="Full name" required onChange={f('fullName')} />
          <input placeholder="College email" type="email" required onChange={f('email')} />
          <input placeholder="Password (8+ chars)" type="password" required onChange={f('password')} />
          <button>Register</button>
        </form>
      </details>
      <p className="hint">Dev demo accounts (only when SEED_DEV_ACCOUNTS=true): student1@skillswap.dev / Student@123</p>
    </main>
  );

  const section = SECTIONS.find((s) => s.id === open);
  return (
    <main>
      <header>
        <div className="logo">Skill<span>Swap</span></div>
        <div>{user.fullName} · {user.verificationStatus} · <b>{dash?.balance ?? 0} credits</b>
          <button className="ghost" aria-label="Toggle theme" onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}>{theme === 'dark' ? '☀️ Light' : '🌙 Dark'}</button>
          <button className="ghost" onClick={() => { localStorage.removeItem('ss_token'); setUser(null); setNotice(''); setErr(''); }}>Log out</button></div>
      </header>
      {err && <p className="err">{err}</p>}{notice && <p className="ok">{notice}</p>}

      {!open && <HoloScene selected={selected} onSelect={setSelected} onOpen={setOpen} />}

      {open && (
        <section className="panel">
          <button className="ghost" onClick={() => setOpen(null)}>← Back to stack</button>
          <h2 style={{ color: section?.color }}>{section?.label}</h2>

          {open === 'dashboard' && dash && <>
            <p>Balance <b>{dash.balance}</b> · Earned {dash.totalEarned} · Spent {dash.totalSpent}</p>
            <h3>Incoming requests</h3>{dash.incoming.map((s: Any) => <SwapRow key={s.id} s={s} run={run} mine={false} />)}
            <h3>Outgoing requests</h3>{dash.outgoing.map((s: Any) => <SwapRow key={s.id} s={s} run={run} mine />)}
            <h3>Sessions</h3>{dash.sessions.map((s: Any) => <SessionRow key={s.id} s={s} run={run} />)}
            <h3>Notifications</h3>{dash.notifications.map((n: Any) => <p key={n.id}>{n.read ? '✓' : '•'} {n.text}</p>)}
          </>}

          {open === 'explore' && <>
            <input placeholder="Search skills or students…" onChange={async (e) =>
              setSkills(await api('/api/skills?q=' + encodeURIComponent(e.target.value)))} />
            {skills.map((s) => (
              <article key={s.id} className="card">
                <b>{s.title}</b> · {s.category} · {s.creditPrice} credits<br />
                <small>by {s.ownerName} · {s.experienceLevel} · {s.availability}</small>
                <p>{s.description}</p>
                {s.ownerId !== user.id && <div className="row">
                  <button onClick={() => run(() => post('/api/swaps', { requestedSkillId: s.id, method: 'CREDIT' }), 'Credit swap requested')}>Request for credits</button>
                  <button onClick={() => {
                    const mine = dash?.mySkills?.[0];
                    if (!mine) { setErr('Add a skill you can teach first (My Skills), then request a direct exchange.'); return; }
                    run(() => post('/api/swaps', { requestedSkillId: s.id, offeredSkillId: mine.id, method: 'DIRECT' }), 'Direct swap requested');
                  }}>Direct exchange (offer: {dash?.mySkills?.[0]?.title ?? '—'})</button>
                </div>}
              </article>))}
          </>}

          {open === 'myskills' && <>
            <form onSubmit={(e) => { e.preventDefault(); run(() => post('/api/skills', {
              title: form.title, category: form.category, description: form.description,
              experienceLevel: form.experienceLevel, availability: form.availability,
              creditPrice: Number(form.creditPrice || 5) }), 'Skill added'); }}>
              <input placeholder="Skill you can teach" required onChange={f('title')} />
              <input placeholder="Category" required onChange={f('category')} />
              <input placeholder="Description" onChange={f('description')} />
              <input placeholder="Experience (Beginner/Intermediate/Advanced)" onChange={f('experienceLevel')} />
              <input placeholder="Availability" onChange={f('availability')} />
              <input placeholder="Credit price" type="number" min="0" onChange={f('creditPrice')} />
              <button>Add skill</button>
            </form>
            {dash?.mySkills.map((s: Any) => <p key={s.id}><b>{s.title}</b> ({s.category}) — {s.creditPrice} credits
              <button className="ghost" onClick={() => run(() => api('/api/skills/' + s.id, { method: 'DELETE' }), 'Deleted')}>Delete</button></p>)}
            <h3>Want to learn</h3>
            <form onSubmit={(e) => { e.preventDefault(); run(() => post('/api/interests',
              { title: form.wantTitle, category: form.wantCategory, goals: form.goals }), 'Interest added'); }}>
              <input placeholder="Skill you want to learn" required onChange={f('wantTitle')} />
              <input placeholder="Category" onChange={f('wantCategory')} />
              <input placeholder="Learning goals" onChange={f('goals')} />
              <button>Add interest</button>
            </form>
            {dash?.interests.map((i: Any) => <p key={i.id}>{i.title}</p>)}
          </>}

          {open === 'swaps' && dash && <>
            <h3>Incoming</h3>{dash.incoming.map((s: Any) => <SwapRow key={s.id} s={s} run={run} mine={false} />)}
            <h3>Outgoing</h3>{dash.outgoing.map((s: Any) => <SwapRow key={s.id} s={s} run={run} mine />)}
            <h3>Schedule a session (accepted swaps)</h3>
            {[...dash.incoming, ...dash.outgoing].filter((s: Any) => s.status === 'ACCEPTED').map((s: Any) => (
              <form key={s.id} onSubmit={(e) => { e.preventDefault(); run(() => post('/api/sessions', {
                swapRequestId: s.id, scheduledAt: new Date(form.when).toISOString(),
                durationMinutes: 60, topic: form.topic || s.requestedSkill }), 'Session scheduled'); }}>
                <span>{s.requestedSkill} with {s.requesterName === user.fullName ? s.recipientName : s.requesterName}</span>
                <input type="datetime-local" required onChange={f('when')} />
                <input placeholder="Topic" onChange={f('topic')} /><button>Schedule</button>
              </form>))}
            <h3>Sessions</h3>{dash.sessions.map((s: Any) => <SessionRow key={s.id} s={s} run={run} />)}
          </>}

          {open === 'profile' && <>
            <p><b>{user.fullName}</b> · {user.email}<br />{user.collegeName}<br />
              Verification: <b>{user.verificationStatus}</b> (manual college-ID check by a verifier)</p>
            <form onSubmit={(e) => { e.preventDefault(); run(() => api('/api/me/profile',
              { method: 'PUT', body: JSON.stringify({ fullName: form.fullName, bio: form.bio }) }), 'Profile saved'); }}>
              <input placeholder="Full name" defaultValue={user.fullName} onChange={f('fullName')} />
              <input placeholder="Bio" defaultValue={user.bio ?? ''} onChange={f('bio')} />
              <button>Save profile</button>
            </form>
            {(user.role === 'ADMIN' || user.role === 'VERIFIER') && <AdminPanel user={user} run={run} />}
          </>}

          {open === 'messages' && <>
            {convs.length === 0 && <p>Messaging unlocks after a swap request is accepted.</p>}
            {convs.map((c) => <button key={c.id} className="ghost" onClick={async () => {
              setActiveConv(c.id); setMsgs(await api(`/api/conversations/${c.id}/messages`)); }}>Chat with {c.with}</button>)}
            {msgs.map((m) => <p key={m.id}><b>{m.senderName}:</b> {m.body}</p>)}
            {activeConv && <form onSubmit={(e) => { e.preventDefault(); run(async () => {
              await post(`/api/conversations/${activeConv}/messages`, { body: form.msg });
              setMsgs(await api(`/api/conversations/${activeConv}/messages`)); }); }}>
              <input placeholder="Message…" required onChange={f('msg')} /><button>Send</button></form>}
          </>}

          {open === 'settings' && <>
            <button onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}>
              Switch to {theme === 'dark' ? 'light' : 'dark'} mode</button>
            <form onSubmit={(e) => { e.preventDefault(); run(() => post('/api/me/password',
              { currentPassword: form.currentPassword, newPassword: form.newPassword }), 'Password changed'); }}>
              <input placeholder="Current password" type="password" required onChange={f('currentPassword')} />
              <input placeholder="New password" type="password" required onChange={f('newPassword')} />
              <button>Change password</button>
            </form>
          </>}
        </section>
      )}
    </main>
  );
}

function SwapRow({ s, run, mine }: Any) {
  return <p className="card"><b>{s.requestedSkill}</b>{s.offeredSkill ? ` ⇄ ${s.offeredSkill}` : ` · ${s.creditPrice} credits`}
    {' '}· {s.method} · <b>{s.status}</b> · {s.requesterName} → {s.recipientName}
    {s.status === 'PENDING' && !mine && <>
      <button onClick={() => run(() => post(`/api/swaps/${s.id}/accept`), 'Accepted — messaging unlocked')}>Accept</button>
      <button className="ghost" onClick={() => run(() => post(`/api/swaps/${s.id}/reject`), 'Rejected')}>Reject</button></>}
    {s.status === 'PENDING' && mine &&
      <button className="ghost" onClick={() => run(() => post(`/api/swaps/${s.id}/cancel`), 'Cancelled')}>Cancel</button>}
  </p>;
}
function SessionRow({ s, run }: Any) {
  return <p className="card"><b>{s.topic}</b> · {new Date(s.scheduledAt).toLocaleString()} · <b>{s.status}</b>
    {' '}({s.teacherName} teaches {s.learnerName})
    {s.status === 'SCHEDULED' && <>
      <button onClick={() => run(() => post(`/api/sessions/${s.id}/confirm-complete`), 'Completion confirmed by you')}>Confirm completed</button>
      <button className="ghost" onClick={() => run(() => post(`/api/sessions/${s.id}/cancel`), 'Session cancelled')}>Cancel</button></>}
  </p>;
}
function AdminPanel({ user, run }: Any) {
  const [rows, setRows] = useState<Any[]>([]);
  useEffect(() => { api(user.role === 'ADMIN' ? '/api/admin/students' : '/api/verifier/pending').then(setRows).catch(() => {}); }, [user.role]);
  return <div><h3>{user.role} panel</h3>
    {rows.map((u) => <p key={u.id}>{u.fullName} · {u.email} · {u.verificationStatus}
      {['VERIFIED', 'REJECTED', 'REQUIRES_REVIEW'].map((st) =>
        <button key={st} className="ghost" onClick={() => run(() => post('/api/verifier/verify', { userId: u.id, status: st }), 'Verification updated')}>{st}</button>)}
    </p>)}
    <p className="hint">Admins/verifiers cannot read private messages — no such endpoint exists.</p></div>;
}
