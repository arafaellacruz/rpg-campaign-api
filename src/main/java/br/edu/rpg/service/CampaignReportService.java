package br.edu.rpg.service;

import br.edu.rpg.model.CampaignSummary;
import br.edu.rpg.model.CharacterRanking;

import java.util.List;

public interface CampaignReportService {

    CampaignSummary summarize(Long campaignId);

    List<CharacterRanking> leaderboard(Long campaignId);
}
