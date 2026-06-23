'use client'
import { Suspense } from 'react'
import JoinForm from './JoinForm'

export default function JoinPage() {
  return (
    <Suspense fallback={<div style={{ height: '100dvh' }} />}>
      <JoinForm />
    </Suspense>
  )
}
