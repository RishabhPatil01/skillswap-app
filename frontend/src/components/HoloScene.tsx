import { useRef, useState } from 'react';
import { Canvas, useFrame } from '@react-three/fiber';
import { Html, Float } from '@react-three/drei';
import * as THREE from 'three';

export const SECTIONS = [
  { id: 'dashboard', label: 'Dashboard', color: '#8b5cf6', preview: 'Credits, requests & sessions at a glance' },
  { id: 'explore', label: 'Explore Skills', color: '#06b6d4', preview: 'Find students teaching what you want' },
  { id: 'myskills', label: 'My Skills', color: '#3b82f6', preview: 'Skills you teach & want to learn' },
  { id: 'swaps', label: 'Swap Requests', color: '#ec4899', preview: 'Direct & credit exchanges' },
  { id: 'profile', label: 'My Profile', color: '#14b8a6', preview: 'Your student profile & verification' },
  { id: 'messages', label: 'Messages', color: '#a855f7', preview: 'Unlocks after a swap is accepted' },
  { id: 'settings', label: 'Settings', color: '#f59e0b', preview: 'Theme, password & preferences' },
] as const;
export type SectionId = (typeof SECTIONS)[number]['id'];

function Window3D({ i, s, selected, onSelect, onOpen }: {
  i: number; s: (typeof SECTIONS)[number]; selected: boolean;
  onSelect: () => void; onOpen: () => void;
}) {
  const ref = useRef<THREE.Group>(null!);
  const [hover, setHover] = useState(false);
  const baseX = (i - 3) * 1.75, baseY = (i - 3) * 0.78, baseZ = -i * 0.55;
  useFrame((_, dt) => {
    const lift = hover ? 1.8 : 0;
    const target = new THREE.Vector3(baseX, baseY + lift * 0.55, baseZ + lift);
    ref.current.position.lerp(target, Math.min(1, dt * 12));
    ref.current.rotation.y = THREE.MathUtils.lerp(ref.current.rotation.y, hover ? 0 : -0.32, dt * 12);
    ref.current.rotation.x = THREE.MathUtils.lerp(ref.current.rotation.x, hover ? 0 : 0.1, dt * 12);
  });
  return (
    <group ref={ref} position={[baseX, baseY, baseZ]}>
      <Float speed={1.4} floatIntensity={0.12} rotationIntensity={0.05}>
        <mesh>
          <planeGeometry args={[5.6, 3.75]} />
          <meshPhysicalMaterial color="#0b1026" transparent opacity={0.72} roughness={0.15} metalness={0.1} />
        </mesh>
        <lineSegments>
          <edgesGeometry args={[new THREE.PlaneGeometry(5.6, 3.75)]} />
          <lineBasicMaterial color={s.color} transparent opacity={selected || hover ? 1 : 0.55} />
        </lineSegments>
        <Html transform distanceFactor={3.4} position={[0, 0, 0.02]} style={{ pointerEvents: 'auto' }}>
          <button
            className="holo-window"
            style={{ borderColor: s.color, boxShadow: `0 0 ${hover ? 34 : selected ? 20 : 14}px ${s.color}66` }}
            aria-label={s.label}
            onMouseEnter={() => setHover(true)}
            onMouseLeave={() => setHover(false)}
            onFocus={onSelect}
            onClick={() => (hover || selected ? onOpen() : onSelect())}
            onDoubleClick={onOpen}
          >
            <span className="holo-title" style={{ color: s.color }}>{s.label}</span>
            <span className="holo-preview">{s.preview}</span>
            <span className="holo-open">{hover || selected ? 'Click to open →' : ''}</span>
          </button>
        </Html>
      </Float>
    </group>
  );
}

export default function HoloScene({ selected, onSelect, onOpen }: {
  selected: SectionId; onSelect: (s: SectionId) => void; onOpen: (s: SectionId) => void;
}) {
  const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  return (
    <div className="holo-wrap" role="navigation" aria-label="SkillSwap sections">
      <Canvas camera={{ position: [0, 0, 11.5], fov: 46 }} dpr={[1, 1.75]} frameloop={reduced ? 'demand' : 'always'}>
        <ambientLight intensity={0.7} />
        <pointLight position={[6, 6, 6]} intensity={60} color="#8b5cf6" />
        <pointLight position={[-6, -3, 5]} intensity={40} color="#06b6d4" />
        {SECTIONS.map((s, i) => (
          <Window3D key={s.id} i={i} s={s} selected={selected === s.id}
            onSelect={() => onSelect(s.id)} onOpen={() => onOpen(s.id)} />
        ))}
      </Canvas>
      {/* Keyboard / small-screen fallback list */}
      <div className="holo-fallback">
        {SECTIONS.map((s) => (
          <button key={s.id} style={{ borderColor: s.color }} onClick={() => onOpen(s.id)}>{s.label}</button>
        ))}
      </div>
    </div>
  );
}
