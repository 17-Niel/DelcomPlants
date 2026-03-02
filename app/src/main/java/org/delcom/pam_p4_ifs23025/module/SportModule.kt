package org.delcom.pam_p4_ifs23025.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_p4_ifs23025.network.sports.service.ISportAppContainer
import org.delcom.pam_p4_ifs23025.network.sports.service.ISportRepository
import org.delcom.pam_p4_ifs23025.network.sports.service.SportAppContainer
import org.delcom.pam_p4_ifs23025.network.sports.service.SportRepository

@Module
@InstallIn(SingletonComponent::class)
object SportModule {
    @Provides
    fun provideNovelContainer(): ISportAppContainer {
        return SportAppContainer()
    }

    @Provides
    fun provideSportRepository(container: ISportAppContainer): ISportRepository {
        return container.sportRepository
    }
}