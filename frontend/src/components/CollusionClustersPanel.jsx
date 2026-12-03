import { GitBranch, Network, Users } from 'lucide-react';
import { Card, CardBody, CardHeader, CardTitle } from './Card';
import { IntegrityBadge } from './IntegrityBadge';
import SimilarityBadge from './SimilarityBadge';

export default function CollusionClustersPanel({ clusters, threshold, onSelectEdge }) {
  if (!Array.isArray(clusters) || clusters.length === 0) {
    return null;
  }

  return (
    <Card>
      <CardHeader className="flex-wrap gap-2">
        <CardTitle className="flex items-center gap-2">
          <Network className="h-4 w-4 text-accent" aria-hidden="true" />
          <span>Collusion Clusters (≥{threshold}% Similarity Rings)</span>
        </CardTitle>
        <span className="text-xs text-text-secondary">
          {clusters.length} connected {clusters.length === 1 ? 'ring' : 'rings'} detected
        </span>
      </CardHeader>

      <CardBody className="grid grid-cols-1 gap-3 lg:grid-cols-2">
        {clusters.map((cluster) => (
          <div
            key={cluster.clusterId}
            className="rounded-xl border border-border-subtle bg-surface/80 p-3.5 text-xs"
          >
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2 font-semibold text-text-primary">
                <Users className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
                <span>
                  Cluster #{cluster.clusterId} — {cluster.memberCount} Students
                </span>
              </div>

              <div className="flex flex-wrap items-center gap-1.5">
                <SimilarityBadge similarityPercent={cluster.avgSimilarity} />
                {cluster.highRiskMemberCount > 0 ? (
                  <span className="rounded-full border border-danger/30 bg-danger-muted px-2 py-0.5 text-[11px] font-medium text-danger">
                    {cluster.highRiskMemberCount} High-Risk Behavior
                  </span>
                ) : null}
              </div>
            </div>

            <div className="mt-2.5 flex flex-wrap gap-1.5">
              {(cluster.members || []).map((member) => (
                <div
                  key={member.submissionId}
                  className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-canvas px-2 py-1"
                >
                  <span className="font-medium text-text-primary">{member.studentName}</span>
                  <span className="font-mono text-[10px] text-text-muted">
                    #{member.submissionId}
                  </span>
                  {member.integrityScore != null ? (
                    <IntegrityBadge
                      compact
                      level={member.integrityLevel}
                      score={member.integrityScore}
                    />
                  ) : null}
                </div>
              ))}
            </div>

            <div className="mt-2.5 space-y-1 border-t border-border-subtle pt-2">
              <p className="flex items-center gap-1 text-[11px] font-medium text-text-secondary">
                <GitBranch className="h-3 w-3" aria-hidden="true" />
                <span>Inspect cluster links:</span>
              </p>
              <div className="flex flex-wrap gap-1.5">
                {(cluster.edges || []).slice(0, 6).map((edge) => (
                  <button
                    key={`${edge.submissionAId}-${edge.submissionBId}`}
                    type="button"
                    onClick={() =>
                      onSelectEdge?.({
                        submissionAId: edge.submissionAId,
                        submissionBId: edge.submissionBId,
                        studentA: edge.studentA,
                        studentB: edge.studentB,
                        similarityPercent: edge.similarityPercent,
                        combinedRiskScore: edge.combinedRiskScore,
                      })
                    }
                    className="rounded-md border border-border-strong bg-card px-2 py-1 text-[11px] text-text-primary transition-colors hover:border-accent hover:bg-card-hover"
                  >
                    {edge.studentA} ↔ {edge.studentB} ({edge.similarityPercent}%)
                  </button>
                ))}
              </div>
            </div>
          </div>
        ))}
      </CardBody>
    </Card>
  );
}
